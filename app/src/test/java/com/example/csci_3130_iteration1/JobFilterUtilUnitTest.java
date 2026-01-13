package com.example.csci_3130_iteration1;
import static org.junit.Assert.assertEquals;

import com.example.csci_3130_iteration1.models.JobPost;
import com.example.csci_3130_iteration1.util.JobFilterUtil;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import kotlinx.coroutines.Job;

public class JobFilterUtilUnitTest {
    private List<JobPost> jobs;

    @Before
    public void setup() {
        jobs = new ArrayList<>();
        jobs.add(new JobPost(
                "Software Engineer",
                "Develop and maintain web applications",
                "Full-Time",
                "40",
                "Vancouver",
                "Experience with Java and React required",
                "Max",
                "icmaxlee@gmail.com",
                "job1",
                "Apply via company website"));

        jobs.add(new JobPost(    "Data Analyst",
                "Analyze large datasets to extract insights",
                "Part-Time",
                "50",
                "Toronto, ON",
                "Proficiency in SQL and Python is a plus",
                "Max",
                "icmaxlee@gmail.com",
                "job2",
                "Send resume to hr@example.com"));
        jobs.add(new JobPost("Marketing Manager",
                "Lead marketing campaigns and brand strategies",
                "Contract",
                "70",
                "Halifax",
                "Experience with digital marketing tools is required",
                "Max",
                "icmaxlee@gmail.com",
                "job3",
                "Submit application through LinkedIn"));
    }

    @Test
    public void testFilterByLocation() {
        List<JobPost> filtered = JobFilterUtil.filterJobs(jobs, "Vancouver", "All", 0);
        assertEquals(1, filtered.size());
        assertEquals("job1", filtered.get(0).getJobId());
    }

    @Test
    public void testFilterByJobType() {
        List<JobPost> filtered = JobFilterUtil.filterJobs(jobs, "", "Part-Time", 0);
        assertEquals(1, filtered.size());
        assertEquals("job2", filtered.get(0).getJobId());
    }

    @Test
    public void testFilterBySalary() {
        List<JobPost> filtered = JobFilterUtil.filterJobs(jobs, "", "All", 60);
        assertEquals(1, filtered.size());
        assertEquals("job3", filtered.get(0).getJobId());
    }

    @Test
    public void testFilterByMultipleCriteria() {
        List<JobPost> filtered = JobFilterUtil.filterJobs(jobs, "Halifax", "Contract", 60);
        assertEquals(1, filtered.size());
        assertEquals("job3", filtered.get(0).getJobId());
    }

    @Test
    public void testFilterNoMatch() {
        List<JobPost> filtered = JobFilterUtil.filterJobs(jobs, "Montreal", "Full-time", 0);
        assertEquals(0, filtered.size());
    }
}
