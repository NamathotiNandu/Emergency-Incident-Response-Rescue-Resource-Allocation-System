package com.aegis.response.repository;

import com.aegis.response.entity.Response;

import org.springframework.data.jpa.repository.JpaRepository;
public interface ResponseRepository extends JpaRepository<Response, Long> {
}