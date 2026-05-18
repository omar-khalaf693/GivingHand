package com.g7_20236062_20236109_20236106_20236041_laila.api;

import com.g7_20236062_20236109_20236106_20236041_laila.DTO.Mapper;
import com.g7_20236062_20236109_20236106_20236041_laila.model.InventoryItem;
import com.g7_20236062_20236109_20236106_20236041_laila.model.Warehouse;
import com.g7_20236062_20236109_20236106_20236041_laila.service.WarehouseService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Path("warehouse")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class WarehouseResource {

    @Inject
    WarehouseService warehouseService;

    @POST
    @Path("create/{userId}")
    public Response createWarehouse(@PathParam("userId")long userId){
        try {
            Warehouse warehouse = warehouseService.createWarehouse(userId);
            Map<String,Object> response = new HashMap<>();
            response.put("message" , "Warehouse created successfully");
            response.put("warehouse_id" , warehouse.getId());
            return Response.status(Response.Status.CREATED).entity(response).build();
        }
        catch (Exception e){
            Map<String,Object> response = new HashMap<>();
            response.put("error" , e.getMessage());
            return Response.status(Response.Status.BAD_REQUEST).entity(response).build();

        }
    }

    @POST
    @Path("{warehouseId}/add/{userId}")
    public  Response addItem(@PathParam("warehouseId") long warehouseId , @PathParam("userId") long userId , InventoryItem item){
        try {
            Warehouse warehouse = warehouseService.addItem(warehouseId,userId,item);
            Map<String,Object> response = new HashMap<>();
            response.put("data", Mapper.toWarehouseDTO(warehouse));
            response.put("message","Item added successfully");
            return Response.status(Response.Status.OK).entity(response).build();
        } catch (Exception e) {
            Map<String,Object> response = new HashMap<>();
            response.put("error",e.getMessage());
            return Response.status(Response.Status.BAD_REQUEST).entity(response).build();
        }

    }
    @POST
    @Path("allocate/{userId}")
    public Response allocateItem(@PathParam("userId")long userId , Map<String,Object> body){
        try {
            long warehouseId = Long.parseLong(body.get("warehouse_id").toString());
            long campaignId = Long.parseLong(body.get("campaign_id").toString());
            String itemName = body.get("item_name").toString();
            int quantity = Integer.parseInt(body.get("quantity").toString());
            InventoryItem item = new InventoryItem();
            item.setName(itemName);
            item.setQuantity(quantity);
            warehouseService.allocateItem(warehouseId,campaignId,userId,item);
            Map<String,Object>response = new HashMap<>();
            response.put("message" , "Resources allocated successfully from inventory to campaign");
            return Response.status(Response.Status.OK).entity(response).build();

        }catch (Exception e){
            Map<String,Object>response = new HashMap<>();
            response.put("error", e.getMessage());
            return Response.status(Response.Status.BAD_REQUEST).entity(response).build();
        }

    }
    @GET
    @Path("{userId}")
    public Response getWarehousesByUser(@PathParam("userId")long userId){
        try {
            List<Warehouse> warehouses = warehouseService.viewWarehouses(userId);
            Map<String,Object> response = new HashMap<>();
            response.put("data",Mapper.toWarehouseDTOS(warehouses));
            return Response.status(Response.Status.OK).entity(response).build();
        } catch (Exception e) {
            Map<String,Object> response = new HashMap<>();
            response.put("error",e.getMessage());
            return Response.status(Response.Status.BAD_REQUEST).entity(response).build();

        }

    }


}
