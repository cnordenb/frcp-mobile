package net.frcp.app.device

import android.content.res.AssetManager
import android.media.AudioAttributes
import android.media.MediaPlayer

enum class UiSound(val file: String) {
    Button("button_sound"),
    Tab("parchment_sound"),
    Click("click_sound"),
    Error("error_sound"),
    View("view_sound"),
    Mute("mute"),
}

interface SoundPlayer {
    fun load(path: String)

    fun play(path: String)

    fun release()
}

class Sounds(private val assets: AssetManager) : SoundPlayer {
    private class Clip(val player: MediaPlayer) {
        var prepared = false
        var startWhenPrepared = false

        fun onPrepared(player: MediaPlayer) {
            prepared = true
            if (startWhenPrepared) startNow(player)
        }

        private fun startNow(player: MediaPlayer) {
            startWhenPrepared = false
            player.start()
        }
    }

    private val clips = LinkedHashMap<String, Clip>(16, 0.75f, true)
    private var playing: Clip? = null

    override fun load(path: String) {
        clip(path)
    }

    override fun play(path: String) {
        stop()
        val c = clip(path) ?: return
        start(c)
    }

    private fun start(c: Clip) {
        playing = c
        if (c.prepared) restart(c.player) else c.startWhenPrepared = true
    }

    fun stop() {
        playing?.let(::halt)
    }

    private fun halt(c: Clip) {
        playing = null
        c.startWhenPrepared = false
        if (c.prepared) rewind(c.player)
    }

    override fun release() {
        playing = null
        for (c in clips.values) c.player.release()
        clips.clear()
    }

    private fun clip(path: String): Clip? = clips[path] ?: newClip(path)

    private fun newClip(path: String): Clip? {
        val c = runCatching { create(path) }.getOrNull() ?: return null
        clips[path] = c
        trim()
        return c
    }

    private fun create(path: String): Clip {
        val player = MediaPlayer()
        val c = Clip(player)
        player.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        try {
            assets.openFd(path).use { player.setDataSource(it.fileDescriptor, it.startOffset, it.length) }
        } catch (e: Exception) {
            player.release()
            throw e
        }
        player.setOnPreparedListener(c::onPrepared)
        player.setOnErrorListener { _, _, _ -> true }
        player.prepareAsync()
        return c
    }

    private fun trim() {
        val spare = clips.entries.filter { it.value !== playing }
        for ((path, c) in spare.take((clips.size - CACHE_SIZE).coerceAtLeast(0))) {
            c.player.release()
            clips.remove(path)
        }
    }

    private companion object {
        const val CACHE_SIZE = 12

        fun restart(player: MediaPlayer) {
            if (player.currentPosition != 0) player.seekTo(0)
            player.start()
        }

        fun rewind(player: MediaPlayer) {
            if (player.isPlaying) player.pause()
            player.seekTo(0)
        }
    }
}
