package com.example.csci_3130_iteration1.util;

import com.example.csci_3130_iteration1.models.JobPost;

import java.util.ArrayList;
import java.util.List;

// For US-6 Test part can delete
public class JobFilterUtil {
    public static List<JobPost> filterJobs(List<JobPost> jobs, String locationFilter, String jobTypeFilter, double minSalary) {
        List<JobPost> filtered = new ArrayList<>();

        for (JobPost job : jobs) {
            if (isJobMatching(job, locationFilter, jobTypeFilter, minSalary)) {
                filtered.add(job);
            }
        }
        return filtered;
    }

    private static boolean isJobMatching(JobPost job, String locationFilter, String jobTypeFilter, double minSalary) {
        if (locationFilter != null && !locationFilter.isEmpty() &&
                !job.getJobLocation().toLowerCase().contains(locationFilter.toLowerCase())) {
            return false;
        }

        if (jobTypeFilter != null && !jobTypeFilter.equalsIgnoreCase("All") &&
                !job.getJobType().equalsIgnoreCase(jobTypeFilter)) {
            return false;
        }

        return parseSalary(job.getSalary()) >= minSalary;
    }

    private static double parseSalary(String salary) {
        try {
            return Double.parseDouble(salary);
        } catch (NumberFormatException e) {
            return -1; // Invalid salary values won't pass the filter
        }
    }
}
