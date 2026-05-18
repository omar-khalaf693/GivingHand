package com.g7_20236062_20236109_20236106_20236041_laila.api;

import com.g7_20236062_20236109_20236106_20236041_laila.DTO.Mapper;
import com.g7_20236062_20236109_20236106_20236041_laila.model.Donation;
import com.g7_20236062_20236109_20236106_20236041_laila.model.DonationStatus;
import com.g7_20236062_20236109_20236106_20236041_laila.service.DonationService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.HashMap;
import java.util.Map;

@Path("donation")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DonationResource {

    @Inject
    DonationService donationService;

    @POST
    @Path("commit/{userId}")
    public Response commitDonation(@PathParam("userId") long userId, Map<String, Object> body) {
        try {
            long campaignId = Long.parseLong(body.get("campaign_id").toString());
            String itemName = body.get("item_name").toString();
            int quantity = Integer.parseInt(body.get("quantity").toString());

            Donation donation = donationService.commitDonation(userId, campaignId, itemName, quantity);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Commitment recorded. Please drop off items at the warehouse.");
            response.put("donation_id", donation.getId());
            return Response.status(Response.Status.OK).entity(response).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        }
    }
    @PUT
    @Path("edit/{donationId}/{userId}")
    public Response editCommitment(@PathParam("donationId") long donationId, @PathParam("userId") long userId, Map<String, Object> body) {
        try {
            int newQuantity = Integer.parseInt(body.get("quantity").toString());
            Donation donation = donationService.editDonation(donationId, userId, newQuantity);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Commitment updated successfully.");
            response.put("data", Mapper.toDonationDTO(donation));
            return Response.ok(response).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        }
    }

    @DELETE
    @Path("cancel/{donationId}/{userId}")
    public Response cancelCommitment(@PathParam("donationId") long donationId, @PathParam("userId") long userId) {
        try {
            donationService.cancelCommitment(donationId , userId);
            return Response.ok("{\"message\":\"Commitment cancelled successfully.\"}").build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        }
    }

    @PUT
    @Path("update-status/{donationId}/{userId}")
    public Response updateStatus(@PathParam("donationId") long donationId, @PathParam("userId") long userId, Map<String, String> body) {
        try {
            DonationStatus newStatus = DonationStatus.valueOf(body.get("status").toUpperCase());
            Donation donation = donationService.updateDonationStatus(donationId, userId, newStatus);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Donation status updated to " + newStatus.name());
            response.put("data", Mapper.toDonationDTO(donation));
            return Response.ok(response).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\":\"Invalid status value\"}").build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        }
    }


}
