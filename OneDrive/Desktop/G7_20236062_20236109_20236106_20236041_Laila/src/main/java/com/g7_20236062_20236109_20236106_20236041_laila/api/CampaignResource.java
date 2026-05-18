package com.g7_20236062_20236109_20236106_20236041_laila.api;

import com.g7_20236062_20236109_20236106_20236041_laila.DTO.CampaignDTO;
import com.g7_20236062_20236109_20236106_20236041_laila.DTO.ItemDTO;
import com.g7_20236062_20236109_20236106_20236041_laila.DTO.Mapper;
import com.g7_20236062_20236109_20236106_20236041_laila.model.Campaign;
import com.g7_20236062_20236109_20236106_20236041_laila.model.CampaignStatus;
import com.g7_20236062_20236109_20236106_20236041_laila.model.Item;
import com.g7_20236062_20236109_20236106_20236041_laila.service.CampaignService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Path("campaign")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CampaignResource {

    @Inject
    private CampaignService campaignService;


    @POST
    @Path("create/{userId}")

    public Response createCampaign(@PathParam("userId") long userId, Campaign campaign) {
        try {
            Campaign created = campaignService.createCampaign(userId, campaign);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Campaign created successfully.");
            response.put("campaign_id", created.getId());
            return Response.status(Response.Status.CREATED).entity(response).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        }
    }

    // 2.2 Update Campaign Status
    @PUT
    @Path("update-status/{campaignId}/{userId}")
    public Response updateStatus(@PathParam("campaignId") long campaignId, @PathParam("userId") long userId, Campaign campaign) {
        try {
            Campaign updated = campaignService.updateCampaignStatus(campaignId, userId, campaign.getCampaignStatus());
            CampaignDTO c = Mapper.toCampaignDTO(updated);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Campaign status updated successfully.");
            response.put("data", c);
            return Response.ok(response).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\":\"Invalid status value\"}").build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        }
    }

    @PUT
    @Path("update-items/{campaignId}/{userId}")
    public Response updateNeededItems(@PathParam("campaignId") long campaignId, @PathParam("userId") long userId, Campaign campaign) {
        try {
            Campaign updated = campaignService.updateNeededList(campaignId, userId, campaign.getNeededItems());
            CampaignDTO c = Mapper.toCampaignDTO(updated);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Needed items updated successfully.");
            response.put("data", c);
            return Response.ok(response).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        }
    }


    @GET
    public Response getAllOpenCampaigns() {
        List<Campaign> campaigns = campaignService.getAllOpenCampaigns();
        if (campaigns.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\":\"No open campaigns found\"}").build();
        }
        Map<String,Object> response = new HashMap<>();
        List<CampaignDTO> dtos = campaigns.stream()
                .map(c -> Mapper.toCampaignDTO(c))
                .collect(Collectors.toList());
        response.put("data" , dtos);
        return Response.ok(response).build();
    }


    @GET
    @Path("/{category}")
    public Response getCampaignsByCategory(@PathParam("category") String category) {
        List<Campaign> campaigns = campaignService.getAllOpenCampaignsByCategory(category);
        if (campaigns.isEmpty()) {
            return Response.status(404).entity("{\"error\":\"No campaigns found for this category\"}").build();
        }
        Map<String,Object> response = new HashMap<>();
        List<CampaignDTO> dtos = campaigns.stream()
                .map(c -> Mapper.toCampaignDTO(c))
                .collect(Collectors.toList());
        response.put("data" , dtos);
        return Response.ok(response).build();
    }
}