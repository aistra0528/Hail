package com.aistra.hail.ui.home

import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.aistra.hail.app.HailData.tags

class HomeAdapter(fragment: HomeFragment) : FragmentStateAdapter(fragment) {
    override fun getItemCount(): Int = tags.size

    // Tag IDs are signed hashes. Keep them distinct from RecyclerView.NO_ID (-1L).
    override fun getItemId(position: Int): Long = tags[position].second.toUInt().toLong()

    override fun containsItem(itemId: Long): Boolean = tags.indices.any { getItemId(it) == itemId }

    override fun createFragment(position: Int): Fragment = PagerFragment().apply {
        arguments = bundleOf(PagerFragment.ARG_TAG_ID to tags[position].second)
    }
}