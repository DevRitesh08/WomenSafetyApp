package com.example.womensafetyapp.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.womensafetyapp.model.Contact;
import com.example.womensafetyapp.repository.ContactRepository;

import java.util.ArrayList;
import java.util.List;

public class ContactViewModel extends ViewModel {

	private final ContactRepository repository = new ContactRepository();
	private final MutableLiveData<List<Contact>> contacts = new MutableLiveData<>(new ArrayList<>());
	private final MutableLiveData<String> message = new MutableLiveData<>();

	public LiveData<List<Contact>> getContacts() {
		return contacts;
	}

	public LiveData<String> getMessage() {
		return message;
	}

	public void startObservingContacts() {
		repository.observeContacts(new ContactRepository.ContactsListener() {
			@Override
			public void onContactsChanged(@NonNull List<Contact> updatedContacts) {
				contacts.setValue(updatedContacts);
			}

			@Override
			public void onError(@NonNull String errorMessage) {
				message.setValue(errorMessage);
			}
		});
	}

	public void addContact(@NonNull String name, @NonNull String phoneNumber) {
		repository.addContact(name, phoneNumber, new ContactRepository.OperationListener() {
			@Override
			public void onSuccess(@NonNull String successMessage) {
				message.setValue(successMessage);
			}

			@Override
			public void onError(@NonNull String errorMessage) {
				message.setValue(errorMessage);
			}
		});
	}

	public void deleteContact(@NonNull String contactId) {
		repository.deleteContact(contactId, new ContactRepository.OperationListener() {
			@Override
			public void onSuccess(@NonNull String successMessage) {
				message.setValue(successMessage);
			}

			@Override
			public void onError(@NonNull String errorMessage) {
				message.setValue(errorMessage);
			}
		});
	}

	@Override
	protected void onCleared() {
		repository.stopObserving();
		super.onCleared();
	}
}
