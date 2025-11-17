package com.app.myapplication

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.myapplication.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch



class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var userDao: UserDao
    private lateinit var adapter: UserAdapter
    private var selectedUserForImage: User? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        userDao = AppDatabase.getDatabase(applicationContext).userDao()
        setupRecyclerView()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

       setSearchbar()
       setOnClickListner()

        userDao.getUsers().observe(this) { users ->
            adapter.updateList(users)
            userDao.getUsers().observe(this) { users ->
                adapter.updateList(users)
                checkEmptyList(users)
            }

        }
    }

    private fun checkEmptyList(users: List<User>) {
        if (adapter.itemCount == 0) {
            binding.tvNoData.visibility = View.VISIBLE
            binding.rvUsers.visibility = View.GONE
        } else {
            binding.tvNoData.visibility = View.GONE
            binding.rvUsers.visibility = View.VISIBLE
        }
    }


    private fun setOnClickListner() {
        binding.btnGraph.setOnClickListener {
            binding.fragmentContainer.visibility = View.VISIBLE
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, GraphFragment())
                .addToBackStack(null)
                .commit()
        }



        binding.etSearch.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                adapter.filter.filter(query ?: "")
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                adapter.filter.filter(newText ?: "")
                return true
            }
        })
    }

    @SuppressLint("RestrictedApi")
    private fun setSearchbar() {

        binding.etSearch.isFocusable = false
        binding.etSearch.isFocusableInTouchMode = false
        binding.etSearch.clearFocus()
        binding.etSearch.setOnClickListener {
            binding.etSearch.isFocusable = true
            binding.etSearch.isFocusableInTouchMode = true
            binding.etSearch.requestFocus()
        }
        val searchEditText = binding.etSearch.findViewById<androidx.appcompat.widget.SearchView.SearchAutoComplete>(
            androidx.appcompat.R.id.search_src_text
        )
        searchEditText.background = ContextCompat.getDrawable(this, R.drawable.outline_bg)
        searchEditText.hint = "Search user..."

        val scale = resources.displayMetrics.density
        val paddingPx = (8 * scale + 0.5f).toInt()
        searchEditText.setPadding(paddingPx, paddingPx, paddingPx, paddingPx)


        binding.btAddUser.setOnClickListener {
            binding.fragmentContainer.visibility = View.VISIBLE
            val fragment = AddUserFragment.newInstance(userDao)
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .addToBackStack(null)
                .commit()
        }
    }

    private fun setupRecyclerView() {

        adapter = UserAdapter(
            mutableListOf(),
            userDao,
            onDelete = { user ->
                lifecycleScope.launch(Dispatchers.IO) { userDao.deleteUser(user) }
            },
            onEdit = { user ->
                binding.fragmentContainer.visibility = View.VISIBLE
                val fragment = AddUserFragment.newInstance(user, userDao)
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, fragment)
                    .addToBackStack(null)
                    .commit()
            },
            onEditImage = { user ->
                openImagePickerForUser(user)
            }

        )

        binding.rvUsers.adapter = adapter
        binding.rvUsers.layoutManager = LinearLayoutManager(this)
        binding.rvUsers.setHasFixedSize(true)

    }

    private fun openImagePickerForUser(user: User) {
        selectedUserForImage = user
        pickImageOnly.launch("image/*")
    }

    private val pickImageOnly =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let {
                lifecycleScope.launch(Dispatchers.IO) {
                    selectedUserForImage?.let { user ->
                        userDao.updateUser(
                            user.copy(imageUri = it.toString())
                        )
                    }
                }
            }
        }
}
