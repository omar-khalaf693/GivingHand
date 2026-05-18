package com.g7_20236062_20236109_20236106_20236041_laila.api;

import com.g7_20236062_20236109_20236106_20236041_laila.DTO.Mapper;
import com.g7_20236062_20236109_20236106_20236041_laila.DTO.UserDTO;
import com.g7_20236062_20236109_20236106_20236041_laila.model.User;
import com.g7_20236062_20236109_20236106_20236041_laila.service.UserService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;


@Path("user")
@Produces(value = MediaType.APPLICATION_JSON)
@Consumes(value = MediaType.APPLICATION_JSON)
public class UserResource {

    @Inject
    private UserService userService;

    @POST
    @Path("register")
    public Response registerUser(User u){
        try {
            User registeredUser = userService.registerUser(u);
            Map<String,Object>response = new HashMap<>();
            response.put("message" , "user successfully registered");
            response.put("data" , Mapper.toUserDTO(registeredUser));

            return Response.status(Response.Status.CREATED).entity(response).build();
        }
        catch (Exception e){
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\": \"" + e.getMessage() + "\"}").build();
        }
    }
    @POST
    @Path("login")
    public Response LoginUser(User u){
        User LoginUser = userService.Login(u.getEmail(),u.getPassword());
        if (LoginUser != null){
            Map<String,Object>response = new HashMap<>();
            response.put("data" , Mapper.toUserDTO(LoginUser));
            response.put("message" , "Login Successful");
            response.put("token" , "JAAS-SESSION-TOKEN");
            return Response.status(Response.Status.OK).entity(response).build();
        }
            Map<String,String> response = new HashMap<>();
            response.put("error" , "Invalid email or password");
            return Response.status(Response.Status.UNAUTHORIZED).entity(response).build();
    }
    @PUT
    @Path("update/{id}/name")
    public Response updateName(@PathParam("id") long id , User u){
        try {
            User updatedUser = userService.updateName(id,u.getName());
            Map<String,Object>response = new HashMap<>();
            response.put("message" , "User updated Successfully");
            response.put("data" , Mapper.toUserDTO(updatedUser));
            return Response.status(Response.Status.OK).entity(response).build();
        } catch (Exception e) {
            return Response.status(Response.Status.NOT_FOUND).entity("{\"error\": \"" + e.getMessage() + "\"}").build();
        }

    }
    @PUT
    @Path("update/{id}/bio")
    public Response updateBio(@PathParam("id") long id , User u){
        try {
            User updatedUser = userService.updateBio(id,u.getBio());
            Map<String,Object>response = new HashMap<>();
            response.put("message" , "User updated Successfully");
            response.put("data" , Mapper.toUserDTO(updatedUser));
            return Response.status(Response.Status.OK).entity(response).build();
        } catch (Exception e) {
            return Response.status(Response.Status.NOT_FOUND).entity("{\"error\": \"" + e.getMessage() + "\"}").build();
        }

    }
}
