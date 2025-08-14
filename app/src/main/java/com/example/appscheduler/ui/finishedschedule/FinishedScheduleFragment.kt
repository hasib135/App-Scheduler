package com.example.appscheduler.ui.finishedschedule

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.appscheduler.R
import com.example.appscheduler.databinding.FragmentFinishedScheduleBinding
import com.example.appscheduler.ui.shared.ScheduleListAdapter

class FinishedScheduleFragment : Fragment() {

    private var _binding: FragmentFinishedScheduleBinding? = null
    private val binding get() = _binding!!
    private val viewModel: FinishedScheduleViewModel by viewModels()
    private lateinit var adapter: ScheduleListAdapter


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFinishedScheduleBinding.inflate(inflater, container, false)
        val root: View = binding.root
        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = ScheduleListAdapter(true) {}
        binding.scheduleRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.scheduleRecyclerView.adapter = adapter

        viewModel.finishedSchedules.observe(viewLifecycleOwner) { list ->
            binding.noScheduleText.visibility =
                if (list.isNullOrEmpty()) View.VISIBLE
                else View.GONE
            adapter.submitList(list)
        }

        val menuHost: MenuHost = requireActivity()

        menuHost.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.main_activity_menu, menu)
                menu.findItem(R.id.menu_add_schedule).setVisible(false)
                menu.findItem(R.id.menu_delete_schedule).setVisible(false)
                val searchItem = menu.findItem(R.id.menu_search)
                searchItem.icon?.let { icon ->
                    val tintColor = ContextCompat.getColor(requireContext(),
                        R.color.action_bar_item_color)
                    icon.setTint(tintColor)
                }
                val searchView = searchItem.actionView as SearchView

                searchView.queryHint = ContextCompat.getString(
                    requireContext(), R.string.query_hint)
                searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
                    override fun onQueryTextChange(newText: String?): Boolean {
                        val query = newText ?: ""
                        adapter.setSearchQuery(query)
                        viewModel.getSearchResultOnFinishedSchedules(query)
                            .observe(viewLifecycleOwner) { results ->
                            adapter.submitList(results)
                        }
                        return true
                    }

                    override fun onQueryTextSubmit(query: String?): Boolean {
                        return true
                    }
                })
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                // Handle menu item clicks if needed
                return false
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onResume() {
        super.onResume()
        (requireActivity() as AppCompatActivity).supportActionBar?.title =
            requireContext().getString(R.string.title_finished_schedules)
    }
}