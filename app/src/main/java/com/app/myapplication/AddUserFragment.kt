package com.app.myapplication

import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.app.myapplication.databinding.FragmentAddUserBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AddUserFragment : Fragment() {

    private lateinit var binding: FragmentAddUserBinding
    private lateinit var userDao: UserDao
    private var selectedImageUri: String? = null
    private var editingUser: User? = null

    companion object {
        private const val ARG_USER = "user"

        fun newInstance(user: User, userDao: UserDao): AddUserFragment {
            return AddUserFragment().apply {
                this.userDao = userDao
                arguments = Bundle().apply { putParcelable(ARG_USER, user) }
            }
        }

        fun newInstance(userDao: UserDao): AddUserFragment {
            return AddUserFragment().apply { this.userDao = userDao }
        }
    }
    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedImageUri = it.toString()
            binding.ivProfilePreview.setImageURI(it)
            binding.ivProfilePreview.visibility = View.VISIBLE
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentAddUserBinding.inflate(inflater, container, false)
        editingUser = arguments?.getParcelable(ARG_USER)

        // Hide preview by default
        binding.ivProfilePreview.visibility = View.GONE

        setupUI()
        loadUserDataIfEditing()
        setOnClickListeners()

        return binding.root
    }

    private fun setupUI() {
        if (editingUser != null) {
            binding.tvTitle.text = "Edit User"
            binding.btUpdate.text = "Update"
        } else {
            binding.tvTitle.text = "Add New User"
            binding.btUpdate.text = "Save"
        }
    }

    private fun setOnClickListeners() {
        binding.ivBack.setOnClickListener { requireActivity().onBackPressedDispatcher.onBackPressed() }
        binding.tvBack.setOnClickListener { requireActivity().onBackPressedDispatcher.onBackPressed() }

        binding.ivProfile.setOnClickListener { pickImage.launch("image/*") }

        binding.btUpdate.setOnClickListener { saveOrUpdateUser() }
    }

    private fun loadUserDataIfEditing() {
        editingUser?.let { user ->
            binding.etName.setText(user.name)
            binding.etEmail.setText(user.email)
            binding.etAge.setText(user.age.toString())

            when (user.gender) {
                "Male" -> binding.rbMale.isChecked = true
                "Female" -> binding.rbFemale.isChecked = true
                "Other" -> binding.rbOther.isChecked = true
            }

            if (user.imageUri.isNotEmpty()) {
                selectedImageUri = user.imageUri
                binding.ivProfilePreview.setImageURI(Uri.parse(user.imageUri))
                binding.ivProfilePreview.visibility = View.VISIBLE
            } else {
                binding.ivProfilePreview.visibility = View.GONE
            }
        }
    }

    private fun saveOrUpdateUser() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val ageText = binding.etAge.text.toString().trim()

        val gender = when {
            binding.rbMale.isChecked -> "Male"
            binding.rbFemale.isChecked -> "Female"
            binding.rbOther.isChecked -> "Other"
            else -> ""
        }

        if (name.isEmpty()) {
            binding.etName.error = "Enter the Name"
            return
        }

        if (email.isEmpty()) {
            binding.etEmail.error = "Enter the Email"
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = "Enter a valid Email"
            return
        }

        if (ageText.isEmpty()) {
            binding.etAge.error = "Enter the Age"
            return
        }

        val age = ageText.toIntOrNull() ?: run {
            binding.etAge.error = "Enter a valid Age"
            return
        }

        if (gender.isEmpty()) {
            Toast.makeText(requireContext(), "Select the Gender", Toast.LENGTH_SHORT).show()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            if (editingUser != null) {
                val updatedUser = editingUser!!.copy(
                    name = name,
                    email = email,
                    age = age,
                    gender = gender,
                    imageUri = selectedImageUri ?: editingUser!!.imageUri
                )
                userDao.updateUser(updatedUser)
            } else {
                val newUser = User(
                    name = name,
                    email = email,
                    age = age,
                    gender = gender,
                    imageUri = selectedImageUri ?: ""
                )
                userDao.insertUser(newUser)
            }

            withContext(Dispatchers.Main) {
                Toast.makeText(
                    requireContext(),
                    if (editingUser != null) "User updated!" else "User saved!",
                    Toast.LENGTH_SHORT
                ).show()
                requireActivity().onBackPressedDispatcher.onBackPressed()
            }
        }
    }
}
