package com.example.appscheduler.ui.appchooser

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.appscheduler.databinding.DialogAppChooserBinding

class AppChooserDialogFragment(
    private val onAppSelected: (packageName: String, appName: String, icon: Drawable) -> Unit
) : DialogFragment() {

    private var _binding: DialogAppChooserBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AppChooserViewModel by viewModels()

    private lateinit var adapter: AppChooserListAdapter
    private lateinit var pm: PackageManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = DialogAppChooserBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        pm = requireContext().packageManager

        adapter = AppChooserListAdapter(emptyList()) { appInfo: ApplicationInfo ->
            onAppSelected(
                appInfo.packageName,
                pm.getApplicationLabel(appInfo).toString(),
                pm.getApplicationIcon(appInfo)
            )
            dismiss()
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        viewModel.apps.observe(viewLifecycleOwner) { apps ->
            adapter.updateApps(apps)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
