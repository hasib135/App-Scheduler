package com.example.appscheduler.ui.scheduledetail

import android.icu.util.Calendar
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import com.example.appscheduler.util.AppSchedulerConstants
import com.example.appscheduler.R
import com.example.appscheduler.databinding.FragmentScheduleDetailBinding
import com.example.appscheduler.util.BitmapConverter
import com.example.appscheduler.model.Schedule
import com.example.appscheduler.ui.appchooser.AppChooserDialogFragment
import com.example.appscheduler.util.BitmapUtil

class ScheduleDetailFragment : Fragment() {

    private var _binding: FragmentScheduleDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ScheduleDetailViewModel by viewModels()
    private var timeInMillis: Long = 0
    private var appPackageName: String? = null
    private var schedule: Schedule? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentScheduleDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        schedule = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arguments?.getParcelable(AppSchedulerConstants.BUNDLE_KEY_SCHEDULE, Schedule::class.java)
        } else {
            @Suppress("DEPRECATION")
            arguments?.getParcelable(AppSchedulerConstants.BUNDLE_KEY_SCHEDULE)
        }


        initPickers()
        schedule?.let {
            binding.titleEdit.setText(it.title)
            binding.saveButton.text = requireContext().getString(R.string.update_schedule)
            appPackageName = it.packageName
            viewModel.setSelectedApp(it.appName, BitmapConverter().toBitmap(it.icon))

            requireActivity().addMenuProvider(object : MenuProvider {
                override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                    menuInflater.inflate(R.menu.main_activity_menu, menu)
                    menu.findItem(R.id.menu_search).setVisible(false)
                    menu.findItem(R.id.menu_add_schedule).setVisible(false)
                    menu.findItem(R.id.menu_delete_schedule).icon?.let { icon ->
                        val tintColor = ContextCompat.getColor(requireContext(),
                            R.color.action_bar_item_color)
                        icon.setTint(tintColor)
                    }
                }

                override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                    showDeleteConfirmationDialog()
                    return false
                }
            }, viewLifecycleOwner, Lifecycle.State.RESUMED)
        }

        // TODO: Title edit text length filter

        observeViewModel()

        binding.selectAppButton.setOnClickListener { openAppChooser() }
        binding.saveButton.setOnClickListener { onSaveClicked() }
    }

    private fun initPickers() {
        timeInMillis = schedule?.scheduledTimeInMillis ?: System.currentTimeMillis()

        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timeInMillis
        binding.datePicker.updateDate(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH))
        binding.timePicker.hour = calendar.get(Calendar.HOUR_OF_DAY)
        binding.timePicker.minute = calendar.get(Calendar.MINUTE)
        binding.timePicker.setIs24HourView(false)

        binding.datePicker.setOnDateChangedListener { _, year, month, dayOfMonth ->
            updateTimeInMillis(
                year,
                month,
                dayOfMonth,
                binding.timePicker.hour,
                binding.timePicker.minute)
        }
        binding.timePicker.setOnTimeChangedListener { _, hourOfDay, minute ->
            updateTimeInMillis(
                binding.datePicker.year,
                binding.datePicker.month,
                binding.datePicker.dayOfMonth,
                hourOfDay,
                minute)
        }
    }

    private fun updateTimeInMillis(
        year: Int,
        month: Int,
        dayOfMonth: Int,
        hourOfDay: Int,
        minute:Int) {
        val calendar = Calendar.getInstance()
        calendar.set(year, month, dayOfMonth, hourOfDay, minute, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        timeInMillis = calendar.timeInMillis
    }

    private fun observeViewModel() {
        viewModel.selectedAppName.observe(viewLifecycleOwner) { name ->
            binding.appNameText.text = name
                ?: ContextCompat.getString(requireContext(), R.string.no_app_selected)
        }

        viewModel.selectedAppIcon.observe(viewLifecycleOwner) { icon ->
            binding.appIconImage.setImageBitmap(icon)
        }

        viewModel.dataStatus.observe(viewLifecycleOwner) { status ->
            when (status) {
                is DataStatus.SaveSuccess -> {
                    Toast.makeText(
                        context,
                        ContextCompat.getString(requireContext(), R.string.schedule_save_toast_msg),
                        Toast.LENGTH_SHORT
                    ).show()
                    requireActivity().supportFragmentManager.popBackStack()
                    viewModel.clearSaveStatus()
                }
                is DataStatus.SaveError -> {
                    binding.errorText.visibility = View.VISIBLE
                    binding.errorText.text = status.message
                }
                is DataStatus.DeleteSuccess -> {
                    Toast.makeText(
                        context,
                        ContextCompat.getString(requireContext(), R.string.schedule_delete_toast_msg),
                        Toast.LENGTH_SHORT
                    ).show()
                    requireActivity().supportFragmentManager.popBackStack()
                    viewModel.clearSaveStatus()
                }
                is DataStatus.DeleteError -> {
                    Toast.makeText(
                        context,
                        status.message,
                        Toast.LENGTH_SHORT
                    ).show()
                }
                is DataStatus.Idle -> {
                    binding.errorText.visibility = View.GONE
                }
            }
        }
    }

    private fun openAppChooser() {
        val dialog = AppChooserDialogFragment { pkg, name, icon ->
            viewModel.setSelectedApp(name, BitmapUtil.drawableToBitmap(icon))
            appPackageName = pkg
        }
        dialog.show(childFragmentManager, "AppChooserDialog")
    }

    private fun onSaveClicked() {
        val title = binding.titleEdit.text.toString()
        viewModel.saveSchedule(title, appPackageName ?: "", timeInMillis, schedule?.id ?: 0L)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onResume() {
        super.onResume()
        (requireActivity() as AppCompatActivity).supportActionBar?.title =
            requireContext().getString(
                schedule?.let {R.string.title_edit_schedule }
                    ?: R.string.title_add_schedule)
    }

    private fun showDeleteConfirmationDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle(ContextCompat.getString(requireContext(), R
                .string.schedule_detail_delete_dialog_title))
            .setMessage(ContextCompat.getString(requireContext(), R
                .string.schedule_detail_delete_dialog_msg))
            .setPositiveButton(ContextCompat.getString(requireContext(), R
                .string.schedule_detail_delete_dialog_positive_button_text)) { dialog, _ ->
                onDeleteConfirm()
                dialog.dismiss()
            }
            .setNegativeButton(ContextCompat.getString(requireContext(), R
                .string.schedule_detail_delete_dialog_negative_button_text)) { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(true)
            .create()
            .show()
    }

    private fun onDeleteConfirm() {
        schedule?.let {
            viewModel.deleteSchedule(it)
        }

    }
}