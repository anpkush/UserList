package com.app.myapplication

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.RecyclerView
import com.app.myapplication.databinding.UserListBinding
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy


class UserAdapter(
    private var userList: MutableList<User>,
    private val userDao: UserDao,
    val onDelete: (User) -> Unit,
    val onEdit: (User) -> Unit,
    val onEditImage: (User) -> Unit
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>(), Filterable {

    private var fullList = mutableListOf<User>()

    init {
        fullList.addAll(userList)
    }

    inner class UserViewHolder(val binding: UserListBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val binding = UserListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return UserViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = userList[position]


        with(holder.binding) {
            tvUserName.text = user.name
            tvEmail.text = user.email

            ivDelete.setOnClickListener { onDelete(user) }
            ivEdit.setOnClickListener { onEdit(user) }
           /* icImage.setOnClickListener {
                onEditImage(user)
            }*/
            uploadImageBtn.setOnClickListener {
                onEditImage(user)
            }


            if (user.imageUri.isNotEmpty()) {
                Glide.with(root.context).load(Uri.parse(user.imageUri)).placeholder(R.drawable.dp)
                    .error(R.drawable.dp).diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                    .skipMemoryCache(false).into(icImage)
            } else {
                icImage.setImageResource(R.drawable.dp)
            }
        }


    }

    override fun getItemCount(): Int = userList.size

    fun updateList(newList: List<User>) {
        userList.clear()
        userList.addAll(newList)

        fullList.clear()
        fullList.addAll(newList)

        notifyDataSetChanged()
    }

    override fun getFilter(): Filter {
        return object : Filter() {

            override fun performFiltering(query: CharSequence?): FilterResults {
                val resultList = mutableListOf<User>()

                if (query.isNullOrEmpty()) {
                    resultList.addAll(fullList)
                } else {
                    val search = query.toString().lowercase()

                    for (item in fullList) {
                        if (item.name.lowercase().contains(search) ||
                            item.email.lowercase().contains(search)
                        ) {
                            resultList.add(item)
                        }
                    }
                }

                return FilterResults().apply {
                    values = resultList
                }
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                val filteredList = results?.values as? List<User> ?: emptyList()

                userList.clear()
                userList.addAll(filteredList)

                notifyDataSetChanged()
            }
        }
    }
}