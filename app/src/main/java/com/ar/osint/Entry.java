package com.ar.osint;

import java.util.List;
import java.util.ArrayList;

public class Entry {

    // ── Meta ──────────────────────────────────────────────
    public int     id;
    public boolean isDraft;
    public boolean isFavourite   = false;
    public String  createdAt;
    public List<String> attachedFiles = new ArrayList<>();

    // ── Section 1: Identity ───────────────────────────────
    public String type;          // Normal / Target / Subject
    public String gender;
	public String riskLevel;
    public String fullName;
    public String username;
    public String aliases;
    public String profileId;
    public String avatarPath;

    // ── Section 2: Personal & Physical ───────────────────
    public String nid;
    public String dob;
    public String age;
    public String bloodGroup;
    public String nationality;
    public String languages;
    public String height;
    public String weight;
    public String hairColor;
    public String eyeColor;
    public String skinTone;
    public String marks;
    public String maritalStatus;
    public String spouse;

    // ── Section 3: Contact ────────────────────────────────
    public List<String> phones;
    public List<String> emails;
    public List<String> socials; // "Platform|URL" format

    // ── Section 4: Address & Location ────────────────────
    public String country;
    public String city;
    public String currentAddress;
    public String permanentAddress;
    public String street;
    public String zipCode;
    public String coordinates;
    public String frequentLocations;

    // ── Section 5: Family & Relationships ────────────────
    public String familyData;

    // ── Section 6: Education ──────────────────────────────
    public String educationLevel;
    public String institution;
    public String institutionType;
    public String passingYear;
    public String degree;
    public String result;
    public String certifications;

    // ── Section 7: Employment & Business ─────────────────
    public String employmentStatus;
    public String company;
    public String jobTitle;
    public String employmentStart;
    public String income;
    public String employmentHistory;
    public String businessOwnership;
    public String registeredCompany;
    public String officeAddress;

    // ── Section 8: Financial ──────────────────────────────
    public String bankDetails;
    public String mfsAccounts;
    public String incomeSource;
    public String loanInfo;
    public String tin;
    public String taxRecords;
    public String creditInfo;
    public String financialRisk;
    public String financialNotes;

    // ── Section 9: Legal & Criminal ──────────────────────
    public String legalStatus;
    public String criminalRecord;
    public String courtCases;
    public String legalDocs;
    public String immigrationRecord;
    public String militaryService;
    public String voterInfo;
    public String legalNotes;

    // ── Section 10: Digital Footprint ────────────────────
    public String primarySocial;
    public String allSocialProfiles;
    public String platformUsernames;
    public String forumHandles;

    // ── Section 11: Assets & Property ────────────────────
    public String vehicles;
    public String realEstate;
    public String businessAssets;
    public String trademarks;
    public String patents;
    public String insurance;
    public String subscriptions;

    // ── Section 12: Technical & Device ───────────────────
    public String primaryDevice;
    public String ipAddresses;
    public String deviceIds;
    public String browserInfo;
    public String wifiNetworks;
    public String bluetoothDevices;
    public String locationHistory;
    public String callLogs;

    // ── Section 13: Intelligence & Analysis ──────────────
    public String timeline; 
    public String behavioralObs;
    public String communicationPatterns;
    public String associates;
    public String organizations;
    public String intelNotes;

    // ── Constructor ───────────────────────────────────────
    public Entry() {}

    // ── Helpers ───────────────────────────────────────────
    public String getFirstPhone() {
        if (phones != null && !phones.isEmpty()) return phones.get(0);
        return "—";
    }

    public String getFirstEmail() {
        if (emails != null && !emails.isEmpty()) return emails.get(0);
        return "—";
    }

    public String getDisplayName() {
        if (fullName != null && !fullName.isEmpty()) return fullName;
        return "Unknown";
    }

    public int getRiskColor() {
        if ("High".equals(riskLevel))   return 0xFFef4444;
        if ("Medium".equals(riskLevel)) return 0xFFf59e0b;
        return 0xFF10b981;
    }
}

