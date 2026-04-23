package com.example.womensafetyapp.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.womensafetyapp.model.Contact;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ContactRepository {

	public interface ContactsListener {
		void onContactsChanged(@NonNull List<Contact> contacts);

		void onError(@NonNull String message);
	}

	public interface OperationListener {
		void onSuccess(@NonNull String message);

		void onError(@NonNull String message);
	}

	private final FirebaseAuth auth = FirebaseAuth.getInstance();
	private final DatabaseReference database = FirebaseDatabase.getInstance().getReference();
	@Nullable
	private ValueEventListener contactsEventListener;

	public boolean observeContacts(@NonNull ContactsListener listener) {
		String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
		if (userId == null) {
			listener.onError("Please login to manage contacts");
			return false;
		}

		DatabaseReference contactsRef = database.child("contacts").child(userId);
		contactsEventListener = new ValueEventListener() {
			@Override
			public void onDataChange(@NonNull DataSnapshot snapshot) {
				List<Contact> contacts = new ArrayList<>();
				for (DataSnapshot contactSnap : snapshot.getChildren()) {
					Contact contact = contactSnap.getValue(Contact.class);
					if (contact != null) {
						contacts.add(contact);
					}
				}
				listener.onContactsChanged(contacts);
			}

			@Override
			public void onCancelled(@NonNull DatabaseError error) {
				listener.onError("Failed to load contacts.");
			}
		};

		contactsRef.addValueEventListener(contactsEventListener);
		return true;
	}

	public void stopObserving() {
		String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
		if (userId == null || contactsEventListener == null) {
			return;
		}

		database.child("contacts").child(userId).removeEventListener(contactsEventListener);
		contactsEventListener = null;
	}

	public void addContact(@NonNull String name, @NonNull String phoneNumber, @NonNull OperationListener listener) {
		String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
		if (userId == null) {
			listener.onError("Please login to add contacts");
			return;
		}

		DatabaseReference userContactsRef = database.child("contacts").child(userId);
		String contactId = userContactsRef.push().getKey();
		if (contactId == null) {
			listener.onError("Failed to create contact");
			return;
		}

		Contact contact = new Contact(contactId, name, phoneNumber);
		userContactsRef.child(contactId).setValue(contact)
				.addOnSuccessListener(unused -> listener.onSuccess("Contact added"))
				.addOnFailureListener(error -> listener.onError("Failed to add contact"));
	}

	public void deleteContact(@NonNull String contactId, @NonNull OperationListener listener) {
		String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
		if (userId == null) {
			listener.onError("Please login to delete contacts");
			return;
		}

		database.child("contacts").child(userId).child(contactId).removeValue()
				.addOnSuccessListener(unused -> listener.onSuccess("Contact deleted"))
				.addOnFailureListener(error -> listener.onError("Failed to delete contact"));
	}
}
