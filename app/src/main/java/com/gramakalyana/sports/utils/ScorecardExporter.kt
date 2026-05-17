package com.gramakalyana.sports.utils

import android.content.Context
import android.content.Intent
import android.graphics.*
import android.net.Uri
import androidx.core.content.FileProvider
import com.gramakalyana.sports.data.model.Match
import java.io.File
import java.io.FileOutputStream

object ScorecardExporter {

    fun shareScorecard(context: Context, match: Match, scoreSummary: String) {
        val bitmap = createScorecardBitmap(match, scoreSummary)
        val uri = saveBitmapAndGetUri(context, bitmap, "match_${match.matchId}.png")
        
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "Check out this match result on Grama-Kalyana Sports!")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Scorecard"))
    }

    private fun createScorecardBitmap(match: Match, scoreSummary: String): Bitmap {
        val width = 1080
        val height = 1920
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        
        val paint = Paint()
        // Background
        paint.color = Color.parseColor("#1B5E20")
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

        // Header
        paint.color = Color.parseColor("#FFEB3B")
        paint.textSize = 80f
        paint.isFakeBoldText = true
        canvas.drawText("GRAMA-KALYANA SPORTS", 100f, 200f, paint)

        // Match Info
        paint.color = Color.WHITE
        paint.textSize = 60f
        canvas.drawText("${match.teamAName} vs ${match.teamBName}", 100f, 400f, paint)
        paint.textSize = 40f
        canvas.drawText("Venue: ${match.venue}", 100f, 500f, paint)
        canvas.drawText("Sport: ${match.sportType}", 100f, 560f, paint)

        // Result
        paint.color = Color.parseColor("#FFEB3B")
        paint.textSize = 70f
        canvas.drawText(match.result, 100f, 800f, paint)

        // Summary
        paint.color = Color.WHITE
        paint.textSize = 45f
        val wrappedText = scoreSummary.chunked(40)
        var yPos = 1000f
        wrappedText.forEach { line ->
            canvas.drawText(line, 100f, yPos, paint)
            yPos += 60f
        }

        return bitmap
    }

    private fun saveBitmapAndGetUri(context: Context, bitmap: Bitmap, fileName: String): Uri? {
        val imagesFolder = File(context.cacheDir, "images")
        imagesFolder.mkdirs()
        val file = File(imagesFolder, fileName)
        val stream = FileOutputStream(file)
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        stream.flush()
        stream.close()
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
}
