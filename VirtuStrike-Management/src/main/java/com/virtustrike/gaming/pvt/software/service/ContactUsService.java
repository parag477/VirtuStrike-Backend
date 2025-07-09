package com.virtustrike.gaming.pvt.software.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.virtustrike.gaming.pvt.software.entity.ContactUs;
import com.virtustrike.gaming.pvt.software.entity.ContactUs.Status;
import com.virtustrike.gaming.pvt.software.model.request.ContactUsModelRequest;
import com.virtustrike.gaming.pvt.software.model.response.ContactUsResponseModel;
import com.virtustrike.gaming.pvt.software.repo.ContactUsRepo;

@Service
public class ContactUsService {

	@Autowired
	public ContactUsRepo contactUsRepo;

	// Add Contact-Us
	public void AddcontactUs(ContactUsModelRequest contactUsModelRequest) throws Exception {
		ContactUs contact = new ContactUs();
		contact.setName(contactUsModelRequest.getName());
		contact.setEmail(contactUsModelRequest.getEmail());
		contact.setMobileNumber(contactUsModelRequest.getMobileNumber());
		contact.setSubject(contactUsModelRequest.getSubject());
		contact.setDescription(contactUsModelRequest.getDescription());
		contactUsRepo.save(contact);
	}

	// Find All Contact
	public List<ContactUsResponseModel> findAllContact(Integer page, Integer size) throws Exception {
		PageRequest pageRequest = PageRequest.of(page, size);
		List<ContactUs> contactList = contactUsRepo.findAll(pageRequest).getContent();

		List<ContactUsResponseModel> contactResponseModel = new ArrayList<>();
		for (ContactUs contactUs : contactList) {
			ContactUsResponseModel responseModel = new ContactUsResponseModel();
			responseModel.setId(contactUs.getId());
			responseModel.setName(contactUs.getName());
			responseModel.setEmail(contactUs.getEmail());
			responseModel.setMobileNumber(contactUs.getMobileNumber());
			responseModel.setSubject(contactUs.getSubject());
			responseModel.setDescription(contactUs.getDescription());
			responseModel.setSubmitted_on(contactUs.getSubmittedOn());
			responseModel.setStatus(contactUs.getStatus());
			responseModel.setRemark(contactUs.getRemark());
			contactResponseModel.add(responseModel);
		}
		return contactResponseModel;
	}

	// Update Status And Remark
	public void updateStatusAndRemark(int id, Status status, String remark) {
		ContactUs contactUs = contactUsRepo.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Contact with ID " + id + " not found"));

		// Update status
		contactUs.setStatus(status);

		// Update remark if provided
		if (remark != null && !remark.trim().isEmpty()) {
			contactUs.setRemark(remark);
		}
		// Save changes
		contactUsRepo.save(contactUs);
	}

	public long countAllContact() {
		return contactUsRepo.count();
	}
}