package com.example.rentequip;

import java.util.ArrayList;
import java.util.List;

public class EnquiryManager {

    private static EnquiryManager instance;
    private List<Enquiry> enquiries;

    private EnquiryManager() {
        enquiries = new ArrayList<>();
        // Dummy data has been removed.
    }

    public static synchronized EnquiryManager getInstance() {
        if (instance == null) {
            instance = new EnquiryManager();
        }
        return instance;
    }

    public List<Enquiry> getEnquiries() {
        return enquiries;
    }

    public void addEnquiry(Enquiry enquiry) {
        enquiries.add(0, enquiry); // Add to the top of the list
    }
}
