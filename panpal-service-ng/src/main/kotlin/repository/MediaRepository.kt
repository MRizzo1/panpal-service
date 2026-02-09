package com.panpal.service.repository

import com.panpal.service.domain.MediaEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface MediaRepository : JpaRepository<MediaEntity, UUID>
