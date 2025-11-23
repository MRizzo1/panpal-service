package service

import org.springframework.stereotype.Service

@Service
class HealthService {

    fun healthCheck(): String {
        return "OK"
    }
}