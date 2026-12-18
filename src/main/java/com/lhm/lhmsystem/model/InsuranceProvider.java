package com.lhm.lhmsystem.model;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

// Association: One provider can issue several policies.
public class InsuranceProvider {

    // Encapsulation: Keeps these details private.
    private final String providerID;
    private final String name;
    private final String contactNumber;
    private final List<InsurancePolicy> policies = new ArrayList<>();

    // Saves the insurer's name and contact number.
    public InsuranceProvider(String providerID, String name, String contactNumber) {
        this.providerID = Person.required(providerID, "Provider ID");
        this.name = Person.required(name, "Provider name");
        this.contactNumber = Person.required(contactNumber, "Contact number");
    }

    // Checks the policy number before adding it to this provider.
    void register(InsurancePolicy policy) {
        for (InsurancePolicy existing : policies) {
            if (existing.getPolicyNumber().equals(policy.getPolicyNumber())) {
                throw new IllegalArgumentException("Policy number already used.");
            }
        }
        policies.add(policy);
    }

    // Returns a read-only list of this provider's policies.
    public List<InsurancePolicy> getPolicies() {
        return Collections.unmodifiableList(policies);
    }

    // Returns the provider ID.
    public String getProviderID() {
        return providerID;
    }

    // Returns the name.
    public String getName() {
        return name;
    }

    // Returns the contact number.
    public String getContactNumber() {
        return contactNumber;
    }
}