package com.aistra.hail.ui.groups

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.aistra.hail.R
import com.aistra.hail.app.HailData
import com.aistra.hail.databinding.FragmentLaunchGroupPickerBinding
import com.aistra.hail.extensions.applyDefaultInsetter
import com.aistra.hail.extensions.isLandscape
import com.aistra.hail.extensions.isRtl
import com.aistra.hail.extensions.paddingRelative
import com.aistra.hail.ui.main.MainFragment
import com.aistra.hail.utils.HPackages
import com.aistra.hail.utils.NameComparator

class LaunchGroupPickerFragment : MainFragment() {
    private var _binding: FragmentLaunchGroupPickerBinding? = null
    private val binding get() = _binding!!
    private val selected = mutableSetOf<String>()
    private var groupId: Int = -1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLaunchGroupPickerBinding.inflate(inflater, container, false)
        groupId = arguments?.getInt(ARG_GROUP_ID, -1) ?: -1
        val apps = HailData.checkedList
            .filter { HailData.getLaunchGroup(it.packageName) == null }
            .mapNotNull { it.applicationInfo }
            .filter { !HPackages.isAppUninstalled(it.packageName) }
            .sortedWith(NameComparator)
        val pickerAdapter = AppPickerAdapter(selected).apply {
            onSelectionChanged = { binding.buttonConfirm.isEnabled = selected.isNotEmpty() }
        }
        binding.recyclerView.apply {
            layoutManager = GridLayoutManager(activity, resources.getInteger(R.integer.apps_span))
            adapter = pickerAdapter
            applyDefaultInsetter { paddingRelative(isRtl, bottom = isLandscape) }
        }
        pickerAdapter.submitList(apps)
        binding.buttonConfirm.isEnabled = false
        binding.buttonCancel.setOnClickListener { findNavController().popBackStack() }
        binding.buttonConfirm.setOnClickListener {
            val group = if (groupId == -1) HailData.newLaunchGroup()
            else HailData.launchGroups.find { it.id == groupId } ?: return@setOnClickListener
            HailData.addAppsToLaunchGroup(group, selected.toList())
            findNavController().popBackStack()
        }
        return binding.root
    }

    override fun onResume() {
        super.onResume()
        activity.supportActionBar?.title =
            getString(if (groupId == -1) R.string.action_new_group else R.string.action_add_app)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val ARG_GROUP_ID = "group_id"
    }
}
