package com.example.contact_app_recycler_view

import android.net.Uri
import android.os.Bundle
import android.text.*
import android.view.LayoutInflater
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.*
import androidx.recyclerview.widget.*

class MainActivity : AppCompatActivity(), ContactAdapter.OnContactActionListener {

    private lateinit var etName: EditText
    private lateinit var etPhone: EditText
    private lateinit var etSearch: EditText
    private lateinit var btnSave: Button
    private lateinit var btnSort: Button
    private lateinit var btnSelectImage: Button
    private lateinit var recyclerView: RecyclerView

    private val contactList = mutableListOf<Contact>()
    private val filteredList = mutableListOf<Contact>()
    private lateinit var adapter: ContactAdapter

    private var selectedImageUri: Uri? = null

    private val pickImage =
        registerForActivityResult(ActivityResultContracts.GetContent()) {
            selectedImageUri = it
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etName = findViewById(R.id.etName)
        etPhone = findViewById(R.id.etPhone)
        etSearch = findViewById(R.id.etSearch)
        btnSave = findViewById(R.id.btnSave)
        btnSort = findViewById(R.id.btnSort)
        btnSelectImage = findViewById(R.id.btnSelectImage)
        recyclerView = findViewById(R.id.recyclerViewContacts)

        filteredList.addAll(contactList)

        adapter = ContactAdapter(filteredList, this)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        btnSave.setOnClickListener { saveContact() }

        btnSort.setOnClickListener {
            contactList.sortBy { it.name.lowercase() }
            filterContacts(etSearch.text.toString())
        }

        btnSelectImage.setOnClickListener {
            pickImage.launch("image/*")
        }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterContacts(s.toString())
            }
        })
    }

    private fun saveContact() {
        val name = etName.text.toString().trim()
        val phone = etPhone.text.toString().trim()

        if (!validateInputs(name, phone, etName, etPhone)) return

        val contact = Contact(name, phone, selectedImageUri?.toString())
        contactList.add(contact)

        filterContacts(etSearch.text.toString())

        etName.text.clear()
        etPhone.text.clear()
        selectedImageUri = null

        Toast.makeText(this, "Contact saved", Toast.LENGTH_SHORT).show()
    }

    private fun filterContacts(query: String) {
        filteredList.clear()

        if (query.isEmpty()) {
            filteredList.addAll(contactList)
        } else {
            for (c in contactList) {
                if (c.name.lowercase().contains(query.lowercase())) {
                    filteredList.add(c)
                }
            }
        }

        adapter.notifyDataSetChanged()
    }

    private fun validateInputs(
        name: String,
        phone: String,
        nameInput: EditText,
        phoneInput: EditText
    ): Boolean {
        var isValid = true

        if (name.isEmpty()) {
            nameInput.error = "Name required"
            isValid = false
        }

        if (phone.isEmpty() || phone.length < 10) {
            phoneInput.error = "Valid phone required"
            isValid = false
        }

        return isValid
    }

    override fun onItemClick(position: Int) {}

    override fun onDeleteClick(position: Int) {
        val contactToDelete = filteredList[position]
        contactList.remove(contactToDelete)
        filterContacts(etSearch.text.toString())

        Toast.makeText(this, "Contact deleted", Toast.LENGTH_SHORT).show()
    }

    override fun onEditClick(position: Int) {
        val contact = filteredList[position]

        val dialogView = LayoutInflater.from(this)
            .inflate(R.layout.activity_dialog_edit_item, null)

        val etEditName = dialogView.findViewById<EditText>(R.id.etEditName)
        val etEditPhone = dialogView.findViewById<EditText>(R.id.etEditPhone)

        etEditName.setText(contact.name)
        etEditPhone.setText(contact.phone)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Edit Contact")
            .setView(dialogView)
            .setPositiveButton("Update", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.show()

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val updatedName = etEditName.text.toString().trim()
            val updatedPhone = etEditPhone.text.toString().trim()

            if (validateInputs(updatedName, updatedPhone, etEditName, etEditPhone)) {
                contact.name = updatedName
                contact.phone = updatedPhone

                filterContacts(etSearch.text.toString())

                Toast.makeText(this, "Updated", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }
    }
}