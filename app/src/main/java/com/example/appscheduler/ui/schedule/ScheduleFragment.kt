package com.example.appscheduler.ui.schedule

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.appscheduler.util.IntentUtil
import com.example.appscheduler.R
import com.example.appscheduler.databinding.FragmentScheduleBinding
import com.example.appscheduler.ui.shared.ScheduleListAdapter

class ScheduleFragment : Fragment() {

    private var _binding: FragmentScheduleBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ScheduleViewModel by viewModels()
    private lateinit var adapter: ScheduleListAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentScheduleBinding.inflate(inflater, container, false)
        val root: View = binding.root
        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = ScheduleListAdapter(false) { schedule ->
            IntentUtil.launchScheduleFragment(requireActivity(), schedule)
        }
        binding.scheduleRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.scheduleRecyclerView.adapter = adapter

        viewModel.pendingSchedules.observe(viewLifecycleOwner) { list ->
            binding.noScheduleText.visibility =
                if (list.isNullOrEmpty()) View.VISIBLE
                else View.GONE
            adapter.submitList(list)
        }


        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.main_activity_menu, menu)
                menu.findItem(R.id.menu_search).setVisible(false)
                menu.findItem(R.id.menu_delete_schedule).setVisible(false)
                menu.findItem(R.id.menu_add_schedule).icon?.let { icon ->
                    val tintColor = ContextCompat.getColor(requireContext(),
                        R.color.action_bar_item_color)
                    icon.setTint(tintColor)
                }
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                IntentUtil.launchScheduleFragment(requireActivity())
                return false
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }

    override fun onResume() {
        super.onResume()
        (requireActivity() as AppCompatActivity).supportActionBar?.title =
            requireContext().getString(R.string.title_upcoming_schedules)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}