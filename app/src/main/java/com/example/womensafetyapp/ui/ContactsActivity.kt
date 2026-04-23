package com.example.womensafetyapp.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.womensafetyapp.databinding.ActivityContactsBinding
import com.example.womensafetyapp.model.Contact
import com.example.womensafetyapp.viewmodel.ContactViewModel

class ContactsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityContactsBinding
    private val contactsList = mutableListOf<Contact>()
    private lateinit var adapter: ContactsAdapter
    private lateinit var viewModel: ContactViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityContactsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        viewModel = ViewModelProvider(this)[ContactViewModel::class.java]

        adapter = ContactsAdapter(contactsList) { contact ->
            deleteContact(contact)
        }
        binding.rvContacts.layoutManager = LinearLayoutManager(this)
        binding.rvContacts.adapter = adapter

        binding.btnAddContact.setOnClickListener {
            val name = binding.etContactName.text.toString()
            val phone = binding.etContactPhone.text.toString()

            if (name.isNotEmpty() && phone.isNotEmpty()) {
                viewModel.addContact(name, phone)
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }

        observeState()
        viewModel.startObservingContacts()
    }

    private fun observeState() {
        viewModel.contacts.observe(this) { updatedContacts ->
            contactsList.clear()
            contactsList.addAll(updatedContacts)
            adapter.notifyDataSetChanged()
        }

        viewModel.message.observe(this) { message ->
            if (message != null) {
                if (message == "Contact added") {
                    clearInputFields()
                }
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun clearInputFields() {
        binding.etContactName.text?.clear()
        binding.etContactPhone.text?.clear()
    }

    private fun deleteContact(contact: Contact) {
        viewModel.deleteContact(contact.id)
    }
}
