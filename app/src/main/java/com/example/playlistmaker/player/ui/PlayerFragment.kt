package com.example.playlistmaker.player.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.core.os.BundleCompat
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.playlistmaker.R
import com.example.playlistmaker.player.domain.models.PlayerState
import com.example.playlistmaker.search.domain.models.Track
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf

class PlayerFragment : Fragment() {

    private lateinit var track: Track
    private val viewModel: PlayerViewModel by viewModel { parametersOf(track) }

    private lateinit var btnPlay: ImageButton
    private lateinit var tvProgress: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_player, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val receivedTrack = BundleCompat.getSerializable(
            requireArguments(), TRACK_KEY, Track::class.java
        )
        if (receivedTrack == null) {
            findNavController().navigateUp()
            return
        }
        track = receivedTrack

        view.findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            findNavController().navigateUp()
        }

        btnPlay = view.findViewById(R.id.btnPlay)
        tvProgress = view.findViewById(R.id.tvProgress)
        btnPlay.setOnClickListener { viewModel.onPlayClicked() }

        viewModel.observeTrack().observe(viewLifecycleOwner) { showTrack(view, it) }
        viewModel.observeState().observe(viewLifecycleOwner) { render(it) }
    }

    override fun onPause() {
        super.onPause()
        if (::track.isInitialized) viewModel.onPause()
    }

    private fun showTrack(view: View, track: Track) {
        val ivCover = view.findViewById<ImageView>(R.id.ivCover)
        val cornerRadiusPx = resources.getDimensionPixelSize(R.dimen.track_artwork_corner_radius)
        Glide.with(this)
            .load(track.getCoverArtwork())
            .placeholder(R.drawable.ic_track_placeholder)
            .error(R.drawable.ic_track_placeholder)
            .transform(RoundedCorners(cornerRadiusPx))
            .into(ivCover)

        view.findViewById<TextView>(R.id.tvTrackName).text = track.trackName
        view.findViewById<TextView>(R.id.tvArtistName).text = track.artistName
        view.findViewById<TextView>(R.id.tvDurationValue).text = track.trackTime

        view.findViewById<View>(R.id.rowAlbum).isVisible = !track.collectionName.isNullOrEmpty()
        view.findViewById<TextView>(R.id.tvAlbumValue).text = track.collectionName

        view.findViewById<View>(R.id.rowYear).isVisible = !track.releaseDate.isNullOrEmpty()
        view.findViewById<TextView>(R.id.tvYearValue).text = track.releaseDate

        view.findViewById<TextView>(R.id.tvGenreValue).text = track.primaryGenreName
        view.findViewById<TextView>(R.id.tvCountryValue).text = track.country
    }

    private fun render(state: PlayerScreenState) {
        btnPlay.isEnabled = state.playerState != PlayerState.DEFAULT
        btnPlay.setImageResource(
            if (state.playerState == PlayerState.PLAYING) R.drawable.ic_pause_100x100
            else R.drawable.ic_play_100x100
        )
        tvProgress.text = state.progress
    }

    companion object {
        private const val TRACK_KEY = "TRACK_KEY"

        fun createArgs(track: Track): Bundle = bundleOf(TRACK_KEY to track)
    }
}