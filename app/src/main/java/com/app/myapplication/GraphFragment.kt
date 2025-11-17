package com.app.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.app.myapplication.databinding.FragmentGraphBinding
import kotlinx.coroutines.launch

class GraphFragment : Fragment() {

    private var _binding: FragmentGraphBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentGraphBinding.inflate(inflater, container, false)

        binding.root.setBackgroundColor(android.graphics.Color.WHITE)

        loadGraphData()

        binding.ivBack.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        return binding.root
    }

    private fun loadGraphData() {
        lifecycleScope.launch {
            val users = AppDatabase.getDatabase(requireContext()).userDao().getUsersList()
            val ages = users.map { it.age }
            binding.ageGraphView.ages = ages

            if (ages.isEmpty()) {
                binding.ageGraphView.ages = listOf(0)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}