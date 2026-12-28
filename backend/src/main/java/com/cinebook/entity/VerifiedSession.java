package com.cinebook.entity;

import java.sql.Timestamp;

public record VerifiedSession(String email, String name, Timestamp expires) {}
