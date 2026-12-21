package com.imaldi.dicoding_event_app.ui.favorite

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.imaldi.dicoding_event_app.R
import com.imaldi.dicoding_event_app.databinding.FragmentEventListBinding
import com.imaldi.dicoding_event_app.ui.ViewModelFactory
import com.imaldi.dicoding_event_app.ui.adapter.EventAdapter
import com.imaldi.dicoding_event_app.ui.detail.DetailActivity

class FavoriteFragment : Fragment() {

    private var _binding: FragmentEventListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: FavoriteViewModel by viewModels {
        ViewModelFactory.getInstance(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEventListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvHeaderTitle.setText(R.string.favorite_events)
        binding.tvHeaderSubtitle.setText(R.string.favorite_subtitle)
        binding.tvEmpty.setText(R.string.no_favorite_events)

        val adapter = EventAdapter(EventAdapter.LayoutType.VERTICAL) { event ->
            val intent = Intent(requireContext(), DetailActivity::class.java).apply {
                putExtra(DetailActivity.EXTRA_EVENT_ID, event.id)
            }
            startActivity(intent)
        }

        binding.rvEvents.layoutManager = LinearLayoutManager(requireContext())
        binding.rvEvents.adapter = adapter

        viewModel.favoriteEvents.observe(viewLifecycleOwner) { events ->
            val isEmpty = events.isEmpty()
            binding.rvEvents.isVisible = !isEmpty
            binding.tvEmpty.isVisible = isEmpty
            adapter.submitList(events)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
