package com.filestech.notes_tech.ui.impression

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import com.filestech.notes_tech.domain.markdown.MarkdownPreviewReader
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.FileOutputStream

/** Whether this device prints at all: a few (TVs, some Android Go) have no print service. */
internal fun impressionPossible(context: Context): Boolean =
    context.packageManager.hasSystemFeature(PackageManager.FEATURE_PRINTING)

/**
 * Opens Android's print screen on [note]: a printer, or "Save as PDF" — the system's own, which asks where
 * to save. Notes Tech sends nothing anywhere: a network printer receives the pages from the print service
 * the user chose, not from the app, which keeps no network permission.
 */
internal fun imprimer(activite: Activity, note: NoteAImprimer) {
    val impression = activite.getSystemService(PrintManager::class.java) ?: return
    impression.print(note.nom, ImpressionDeLaNote(activite.applicationContext, note), null)
}

/**
 * The bridge to the print screen: it asks for the pages ([onLayout]) at each change of paper or margins,
 * then for the PDF ([onWrite]). Both run off the main thread — a long note takes a while to read and
 * measure — and stop when the print screen cancels.
 *
 * ⚠️ It holds the note's text until the print screen is done with it ([onFinish]) — a vault closed in
 * between included: the user asked for this text to be printed while it was on screen. Then it lets go of
 * it: the print framework may keep the adapter well after the job.
 *
 * Every call comes on the main thread, the coroutines' too ([MainScope]): [fini] needs no lock.
 */
private class ImpressionDeLaNote(private val context: Context, note: NoteAImprimer) : PrintDocumentAdapter() {

    private val portee = MainScope()
    private var note: NoteAImprimer? = note
    private var travail: Job? = null
    private var pages: PagesImprimees? = null

    /** The job is over ([onFinish]): its work is cancelled, and no callback is owed to anyone. */
    private var fini = false

    override fun onLayout(
        anciens: PrintAttributes?,
        nouveaux: PrintAttributes,
        annulation: CancellationSignal,
        rappel: LayoutResultCallback,
        extras: Bundle?,
    ) {
        travail?.cancel()
        pages = null
        val aImprimer = note
        if (annulation.isCanceled || aImprimer == null) {
            rappel.onLayoutCancelled()
            return
        }
        val job = portee.launch {
            try {
                val mesurees = withContext(Dispatchers.Default) {
                    val verifier = { ensureActive() }
                    val blocs = MarkdownPreviewReader.read(aImprimer.contenu, verifier)
                    PagesImprimees(context, nouveaux, ElementsImprimes.de(aImprimer.titre, blocs), verifier)
                }
                pages = mesurees
                val info = PrintDocumentInfo.Builder("${aImprimer.nom}.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(mesurees.nombre)
                    .build()
                rappel.onLayoutFinished(info, true)
            } catch (e: CancellationException) {
                if (!fini) rappel.onLayoutCancelled()
                throw e
            } catch (e: Exception) {
                Timber.w(e, "impression : mise en page")
                rappel.onLayoutFailed(null)
            }
        }
        travail = job
        annulation.setOnCancelListener { job.cancel() }
    }

    override fun onWrite(
        demandees: Array<out PageRange>,
        destination: ParcelFileDescriptor,
        annulation: CancellationSignal,
        rappel: WriteResultCallback,
    ) {
        if (annulation.isCanceled) {
            rappel.onWriteCancelled()
            return
        }
        val mesurees = pages ?: run {
            rappel.onWriteFailed(null)
            return
        }
        val job = portee.launch {
            try {
                // Every page, said so: the print screen keeps those it asked for. The stream is not closed:
                // the file is the print screen's, which closes it.
                withContext(Dispatchers.IO) {
                    mesurees.ecrire(FileOutputStream(destination.fileDescriptor)) { ensureActive() }
                }
                rappel.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
            } catch (e: CancellationException) {
                if (!fini) rappel.onWriteCancelled()
                throw e
            } catch (e: Exception) {
                Timber.w(e, "impression : ecriture")
                rappel.onWriteFailed(null)
            }
        }
        travail = job
        annulation.setOnCancelListener { job.cancel() }
    }

    override fun onFinish() {
        fini = true
        portee.cancel()
        pages = null
        note = null
    }
}
