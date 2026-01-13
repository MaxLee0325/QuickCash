package com.example.csci_3130_iteration1.models;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class VirtualJobDataUS6 {

    private static final String DB_URL = "https://csci-3130-iteration1-default-rtdb.firebaseio.com/";
    private static final String JOBS_REF = "JobPosts";
    private static final String APPLY_METHOD = "Apply on company website";
    private static final String EMPLOYMENT_FULL_TIME = "Full-time";
    private static final String EMPLOYMENT_PART_TIME = "Part-time";
    private static final String EMPLOYMENT_CONTRACT = "Contract";
    private static final String NAME_JOHN = "John Doe";
    private static final String NAME_JANE = "Jane Smith";
    private static final String NAME_ALICE = "Alice Brown";
    private static final String NAME_MICHAEL = "Michael Johnson";
    private static final String EMAIL_JOHN = "john.doe@example.com";
    private static final String EMAIL_JANE = "jane.smith@example.com";
    private static final String EMAIL_ALICE = "alice.brown@example.com";
    private static final String EMAIL_MICHAEL = "michael.johnson@example.com";
    private static final String LOCATION_VANCOUVER = "Vancouver";
    private static final String LOCATION_TORONTO = "Toronto";
    private static final String LOCATION_HALIFAX = "Halifax";
    private static final String LOCATION_DALHOUSIE = "Dalhousie University";

    public static void seedData() {
        FirebaseDatabase database = FirebaseDatabase.getInstance(DB_URL);
        DatabaseReference jobsRef = database.getReference(JOBS_REF);

        JobPost job1 = new JobPost(
                "Software Engineer",
                "Develop and maintain software applications",
                EMPLOYMENT_FULL_TIME,
                "70",
                LOCATION_VANCOUVER,
                "Experience with Java and React required",
                NAME_JOHN,
                EMAIL_JOHN,
                "job1",
                APPLY_METHOD
        );

        JobPost job2 = new JobPost(
                "Data Analyst",
                "Analyze and interpret complex datasets",
                EMPLOYMENT_PART_TIME,
                "50",
                LOCATION_TORONTO,
                "Proficiency in SQL and Python preferred",
                NAME_JANE,
                EMAIL_JANE,
                "job2",
                APPLY_METHOD
        );

        JobPost job3 = new JobPost(
                "UX/UI Designer",
                "Design intuitive and user-friendly interfaces",
                EMPLOYMENT_CONTRACT,
                "90",
                LOCATION_HALIFAX,
                "Experience with Figma and Adobe XD required",
                NAME_ALICE,
                EMAIL_ALICE,
                "job3",
                APPLY_METHOD
        );

        JobPost job4 = new JobPost(
                "Senior Developer",
                "Lead development teams",
                EMPLOYMENT_FULL_TIME,
                "80",
                LOCATION_VANCOUVER,
                "Experience with web-based architecture preferred",
                NAME_MICHAEL,
                EMAIL_MICHAEL,
                "job4",
                APPLY_METHOD
        );

        JobPost job5 = new JobPost(
                "Software Engineer",
                "Lead development teams and review code",
                EMPLOYMENT_FULL_TIME,
                "80",
                LOCATION_DALHOUSIE,
                "Experience with cloud-based architecture required",
                NAME_MICHAEL,
                EMAIL_MICHAEL,
                "job5",
                APPLY_METHOD
        );

        JobPost job6 = new JobPost(
                "Senior Developer",
                "Lead development teams and review code",
                EMPLOYMENT_FULL_TIME,
                "80",
                LOCATION_DALHOUSIE,
                "Experience with cloud architecture preferred",
                NAME_MICHAEL,
                EMAIL_MICHAEL,
                "job6",
                APPLY_METHOD
        );

        jobsRef.child(job1.getJobId()).setValue(job1);
        jobsRef.child(job2.getJobId()).setValue(job2);
        jobsRef.child(job3.getJobId()).setValue(job3);
        jobsRef.child(job4.getJobId()).setValue(job4);
        jobsRef.child(job5.getJobId()).setValue(job5);
        jobsRef.child(job6.getJobId()).setValue(job6);
    }
}

