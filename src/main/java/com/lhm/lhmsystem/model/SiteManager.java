package com.lhm.lhmsystem.model;

// Inheritance: SiteManager gets the common details from Person.
public class SiteManager extends Person {

    // Encapsulation: The site name can be read through its getter.
    private final String siteName;

    // Saves the manager's details and checks the site name.
    public SiteManager(String personID, String name, String phoneNumber,
                       String email, String siteName) {
        // Inheritance: Person saves the shared personal details.
        super(personID, name, phoneNumber, email);
        this.siteName = required(siteName, "Site name");
    }

    // Returns the name of the site this manager looks after.
    public String getSiteName() {
        return siteName;
    }

    // Polymorphism: Returns "Site Manager" for this role.
    @Override
    public String getRole() {
        return "Site Manager";
    }

    // Requests a copy of all the courses recorded in the system.
    public java.util.List<TreatmentCourse> requestCourseList(
            com.lhm.lhmsystem.LHMSystem system) {
        return system.getCourses();
    }
}