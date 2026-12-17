package id.assifa.tnplayer

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class MainActivity : Activity() {
    private var player: ExoPlayer? = null
    private lateinit var playerView: PlayerView
    private lateinit var status: TextView
    private val purple = Color.rgb(126, 75, 190)
    private val screenBackgroundColor = Color.rgb(18, 15, 27)
    private val pickerRequest = 4102

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = screenBackgroundColor
        window.navigationBarColor = screenBackgroundColor
        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 26, 22, 18)
            setBackgroundColor(screenBackgroundColor)
            contentDescription = "Layar utama TN Player"
        }
        val heading = TextView(this).apply {
            text = "TN PLAYER"
            textSize = 25f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER_VERTICAL
            contentDescription = "TN Player, pemutar video yang dirancang ramah tunanetra"
        }
        root.addView(heading, LinearLayout.LayoutParams(-1, 58))
        val intro = TextView(this).apply {
            text = "Pemutar video offline dengan navigasi yang mendukung TalkBack."
            textSize = 16f
            setTextColor(Color.LTGRAY)
            setPadding(0, 4, 0, 16)
        }
        root.addView(intro)
        val choose = Button(this).apply {
            text = "Pilih video dari perangkat"
            textSize = 17f
            contentDescription = "Pilih berkas video MP4 atau MKV dari perangkat"
            setOnClickListener { openVideoPicker() }
        }
        root.addView(choose, LinearLayout.LayoutParams(-1, 60))
        playerView = PlayerView(this).apply {
            useController = true
            contentDescription = "Pemutar video. Kontrol pemutaran dapat diakses dengan TalkBack."
            setBackgroundColor(Color.BLACK)
        }
        val playerParams = LinearLayout.LayoutParams(-1, 0, 1f).apply { topMargin = 18; bottomMargin = 12 }
        root.addView(playerView, playerParams)
        status = TextView(this).apply {
            text = "Belum ada video dipilih. Pilih video untuk mulai menonton."
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(4, 10, 4, 10)
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            contentDescription = text.toString()
        }
        root.addView(status, LinearLayout.LayoutParams(-1, -2))
        val subtitleInfo = TextView(this).apply {
            text = "Fitur berikutnya: pembacaan subtitle hardsub melalui OCR offline dan sinkronisasi waktu."
            textSize = 14f
            setTextColor(Color.rgb(205, 190, 225))
            setPadding(4, 8, 4, 4)
        }
        root.addView(subtitleInfo)
        setContentView(root)
    }

    private fun openVideoPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "video/*"
        }
        startActivityForResult(intent, pickerRequest)
    }

    @Deprecated("Deprecated by Android, retained for compatibility with minSdk 23")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == pickerRequest && resultCode == RESULT_OK) {
            val uri: Uri = data?.data ?: return
            try { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: SecurityException) { }
            startPlayback(uri)
        }
    }

    private fun startPlayback(uri: Uri) {
        player?.release()
        player = ExoPlayer.Builder(this).build().also { exo ->
            playerView.player = exo
            exo.setMediaItem(MediaItem.fromUri(uri))
            exo.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    status.text = when (playbackState) {
                        Player.STATE_BUFFERING -> "Video sedang dimuat."
                        Player.STATE_READY -> "Video siap diputar."
                        Player.STATE_ENDED -> "Pemutaran video selesai."
                        Player.STATE_IDLE -> "Pemutar siap."
                        else -> "Status pemutaran berubah."
                    }
                    status.announceForAccessibility(status.text)
                }
            })
            exo.prepare()
            exo.playWhenReady = true
        }
        status.text = "Video dipilih. Memuat pemutaran."
    }

    override fun onStop() {
        super.onStop()
        player?.pause()
    }

    override fun onDestroy() {
        playerView.player = null
        player?.release()
        player = null
        super.onDestroy()
    }
}
