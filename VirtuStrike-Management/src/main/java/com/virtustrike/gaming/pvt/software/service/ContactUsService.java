package com.virtustrike.gaming.pvt.software.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.virtustrike.gaming.pvt.software.entity.ContactUs;
import com.virtustrike.gaming.pvt.software.model.request.ContactUsModelRequest;
import com.virtustrike.gaming.pvt.software.model.response.ContactUsResponseModel;
import com.virtustrike.gaming.pvt.software.repo.ContactUsRepo;

@Service
public class ContactUsService {
	@Autowired
	public ContactUsRepo contactUsRepo;

	public void AddcontactUs(ContactUsModelRequest contactUsModelRequest) throws Exception {

		ContactUs contact = new ContactUs();
		contact.setName(contactUsModelRequest.getName());
		contact.setEmail(contactUsModelRequest.getEmail());
		contact.setMobileNumber(contactUsModelRequest.getMobileNumber());
		contact.setSubject(contactUsModelRequest.getSubject());
		contact.setDescription(contactUsModelRequest.getDescription());
		ContactUs contactUs = contactUsRepo.save(contact);
	}

	public List<ContactUsResponseModel> findAllContact(Integer page, Integer size) throws Exception {
		org.springframework.data.domain.Page<ContactUs> contactPage = contactUsRepo.findAll(PageRequest.of(page, size));
		List<ContactUs> contactList = contactPage.getContent();

		List<ContactUsResponseModel> contactResponseModel = new ArrayList<>();
		for (ContactUs contactUs : contactList) {
			ContactUsResponseModel responseModel = new ContactUsResponseModel();
			responseModel.setName(contactUs.getName());
			responseModel.setEmail(contactUs.getEmail());
			responseModel.setMobileNumber(contactUs.getMobileNumber());
			responseModel.setSubject(contactUs.getSubject());
			responseModel.setDescription(contactUs.getDescription());
			contactResponseModel.add(responseModel);
		}
		return contactResponseModel;
	}
}