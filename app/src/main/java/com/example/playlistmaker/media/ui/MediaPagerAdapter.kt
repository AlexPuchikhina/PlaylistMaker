package com.example.playlistmaker.media.ui

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter

class MediaPagerAdapter(
    fragmentManager: FragmentManager,
    lifecycle: Lifecycle
) : FragmentStateAdapter(fragmentManager, lifecycle) {

    override fun getItemCount(): Int = TABS_COUNT

    override fun createFragment(position: Int): Fragment = when (position) {
        FAVORITES_POSITION -> FavoritesFragment.newInstance()
        else -> PlaylistsFragment.newInstance()
    }

    companion object {
        const val TABS_COUNT = 2
        const val FAVORITES_POSITION = 0
    }
}