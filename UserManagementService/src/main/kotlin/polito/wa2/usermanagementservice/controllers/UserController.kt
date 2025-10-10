package polito.wa2.usermanagementservice.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import polito.wa2.usermanagementservice.dtos.UserDTO
import polito.wa2.usermanagementservice.services.UserService
import java.net.URI
import org.springframework.security.access.prepost.PreAuthorize // Import for @PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.security.oauth2.jwt.Jwt


@RestController
@RequestMapping("/api/v1")
@Validated
@Tag(name = "Users", description = "User management API")
class UserController (private val userService: UserService) {

    @Operation(summary = "Get all users",
        description = "Get all users in the database")
    @ApiResponse(
        responseCode = "200", description = "Users retrieved successfully"
    )
    @ApiResponse(
        responseCode = "500", description = "Internal server error"
    )
    @GetMapping("/users")
    @PreAuthorize("hasRole('MANAGER')") // Only Managers can view all users
    fun getAllUsers(): List<UserDTO> {
        return userService.getAllUsers()
    }


    @Operation(summary = "Get all CUSTOMERS", description = "Get all CUSTOMERS in the database")
    @ApiResponse(
        responseCode = "200", description = "CUSTOMERS retrieved successfully"
    )
    @ApiResponse(
        responseCode = "500", description = "Internal server error"
    )
    @GetMapping("/customers")
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF')") // Managers and Staff can view all customers
    fun getAllCustomers(): List<UserDTO> {
        return userService.getAllCustomers()
    }

    @Operation(summary = "Get all STAFF", description = "Get all STAFF in the database")
    @ApiResponse(
        responseCode = "200", description = "STAFF retrieved successfully"
    )
    @ApiResponse(
        responseCode = "500", description = "Internal server error"
    )
    @GetMapping("/staff")
    @PreAuthorize("hasRole('MANAGER')") // Only Managers can view all staff
    fun getAllStaff(): List<UserDTO> {
        return userService.getAllStaff()
    }

    @Operation(summary = "Get all FLEET_MANAGERS", description = "Get all FLEET_MANAGERS in the database")
    @ApiResponse(
        responseCode = "200", description = "FLEET_MANAGERS retrieved successfully"
    )
    @ApiResponse(
        responseCode = "500", description = "Internal server error"
    )
    @GetMapping("/fleet-managers")
    @PreAuthorize("hasRole('MANAGER')") // Only Managers can view all fleet managers
    fun getAllFleetManagers(): List<UserDTO> {
        return userService.getAllFleetManagers()
    }

    @Operation(summary = "Get user by userID",
        description = "retrieve a user by its ID")
    @ApiResponse(
        responseCode = "200", description = "User retrieved successfully"
    )
    @ApiResponse(
        responseCode = "404", description = "User not found"
    )
    @ApiResponse(
        responseCode = "500", description = "Internal server error"
    )
    @GetMapping("/users/{userId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF','CUSTOMER','RESERVATION_SYSTEM','FLEET_MANAGER')")
    fun getUserById(@PathVariable userId: String, authentication: Authentication): ResponseEntity<UserDTO> {

        val jwt= authentication.principal as Jwt
        val roles = (jwt.getClaimAsMap("realm_access")["roles"] as? Collection<*>)?.map { it.toString() } ?: emptyList()


        if ("CUSTOMER" in roles) {
            val authUserId = jwt.claims["sub"] as? String
                ?: return ResponseEntity.status(403).build()

            if (authUserId!= userId) {
                return ResponseEntity.status(403).build()
            }
        }

        return ResponseEntity.ok(userService.getUserById(userId))
    }

//    @Operation(summary = "Create a new User",
//        description = "Create a new User")
//    @ApiResponse(
//        responseCode = "201", description = "User created successfully"
//    )
//    @ApiResponse(
//        responseCode = "400", description = "Invalid request parameters"
//    )
//    @ApiResponse(
//        responseCode = "409", description = "Email already existing"
//    )
//    @ApiResponse(
//        responseCode = "500", description = "Internal server error"
//    )
//    @PostMapping("/users")
//    @PreAuthorize("hasRole('MANAGER')") // Only Managers can create new users
//    fun createUser(@RequestBody @Valid userDTO: UserDTO): ResponseEntity<String> {
//        val newId = userService.createUser(userDTO)
//        val location = URI.create("http://localhost:8081/api/v1/users/$newId")
//        return ResponseEntity.created(location).body(newId)
//    }


    @Operation(summary = "Update an existing user",
        description = "Update an existing user")
    @ApiResponse(
        responseCode = "200", description = "user updated successfully"
    )
    @ApiResponse(
        responseCode = "400", description = "Invalid request parameters"
    )
    @ApiResponse(
        responseCode = "404", description = "User not found"
    )
    @ApiResponse(
        responseCode = "409", description = "Email already existing"
    )
    @ApiResponse(
        responseCode = "500", description = "Internal server error"
    )
    @PutMapping("/users/{userId}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasAnyRole('MANAGER', 'STAFF','CUSTOMER','FLEET_MANAGER')")
    fun updateUser(@PathVariable userId: String, @RequestBody @Valid userDTO: UserDTO, authentication: Authentication): ResponseEntity<UserDTO> {

        val jwt= authentication.principal as Jwt
        val roles = (jwt.getClaimAsMap("realm_access")["roles"] as? Collection<*>)?.map { it.toString() } ?: emptyList()


        if ("CUSTOMER" in roles) {
            val authUserId = jwt.claims["sub"] as? String
                ?: return ResponseEntity.status(403).build()

            if (authUserId!= userId) {
                return ResponseEntity.status(403).build()
            }
        }

        return ResponseEntity.ok(userService.updateUser(userId, userDTO))
    }

// DA DECIDERE SE IMPLEMENTARLO O NO
//    @Operation(summary = "Delete a user",
//        description = "Delete a user by its ID")
//    @ApiResponse(
//        responseCode = "204", description = "User deleted successfully"
//    )
//    @ApiResponse(
//        responseCode = "404", description = "User not found"
//    )
//    @ApiResponse(
//        responseCode = "500", description = "Internal server error"
//    )
//    @DeleteMapping("/users/{userId}")
//    @ResponseStatus(HttpStatus.NO_CONTENT)
//    @PreAuthorize("hasRole('MANAGER')") // Only Managers can delete users
//    fun deleteUser(@PathVariable userId: String) {
//        userService.deleteUser(userId)
//    }

    @Operation(
        summary = "Update a customer's reliability score",
        description = "Increment or decrement the reliability score of a customer by a given delta. Only customers are allowed."
    )
    @ApiResponse(
        responseCode = "200", description = "Reliability score updated successfully"
    )
    @ApiResponse(
        responseCode = "400", description = "Invalid request parameters"
    )
    @ApiResponse(
        responseCode = "404", description = "User not found"
    )
    @ApiResponse(
        responseCode = "500", description = "Internal server error"
    )
    @PutMapping("/users/{userId}/reliability")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('MANAGER') or hasRole('RESERVATION_SYSTEM')") // Only Managers can update reliability scores
    fun updateReliabilityScore(
        @PathVariable userId: String,
        @RequestBody delta: Int
    ): Int {
        return userService.updateReliabilityScore(userId, delta)
    }

}