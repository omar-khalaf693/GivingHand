package com.g7_20236062_20236109_20236106_20236041_laila.service;

import com.g7_20236062_20236109_20236106_20236041_laila.model.*;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


import java.util.List;

@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class WarehouseService {
    @PersistenceContext(unitName = "PU")
    private EntityManager em;

    @Inject
    private NotificationProducer notificationProducer;


    public Warehouse createWarehouse(long userId)throws Exception{
        User user = em.find(User.class , userId);
        if (user == null) throw new Exception("user not found");
        if (user.getUserRole() != UserRole.ORGANIZATION) throw new Exception("not authorizad");

        Warehouse warehouse = new Warehouse();
        warehouse.setUser(user);
        em.persist(warehouse);
        return warehouse;

    }

    public Warehouse addItem(long warehouseId , long userId , InventoryItem item)throws Exception{
        Warehouse warehouse = em.find(Warehouse.class,warehouseId);
        User user = em.find(User.class,userId);
        if (warehouse == null) throw new Exception("warehouse not found");
        if (user == null) throw new Exception("user not found");
        if (user.getUserRole() != UserRole.ORGANIZATION || userId != warehouse.getUser().getId()) throw new Exception("not authorized");
        InventoryItem existing = warehouse.getItems().stream()
                .filter(i -> i.getName().equalsIgnoreCase(item.getName()))
                .findFirst()
                .orElse(null);
        if (existing != null){
            existing.setQuantity(existing.getQuantity() + item.getQuantity());
            em.merge(existing);
        }
        else {
            InventoryItem newItem = new InventoryItem();
            newItem.setQuantity(item.getQuantity());
            newItem.setWarehouse(warehouse);
            newItem.setCategory(item.getCategory());
            newItem.setName(item.getName());
            warehouse.getItems().add(newItem);
            em.persist(newItem);
        }
        em.merge(warehouse);
        return warehouse;
    }

    public void allocateItem(long warehouseId ,long campaignId , long userId , InventoryItem item)throws Exception{
        Warehouse warehouse = em.find(Warehouse.class,warehouseId);
        Campaign campaign = em.find(Campaign.class,campaignId);
        User user = em.find(User.class,userId);
        if (warehouse == null) throw new Exception("warehouse not found");
        if (campaign == null) throw new Exception("campaign not found");
        if (user ==  null)throw new Exception("user not found");
        if (warehouse.getUser().getId() != userId) throw new Exception("not authorized");

        Item campaignItem = campaign.getNeededItems().stream()
                .filter(ci -> ci.getName().equalsIgnoreCase(item.getName()))
                .findFirst()
                .orElseThrow(()->new Exception("item not found in campaign"));


        InventoryItem warehouseItem = warehouse.getItems().stream()
                .filter(i -> i.getName().equalsIgnoreCase(item.getName()))
                .findFirst()
                .orElseThrow(() -> new Exception("Item not found in warehouse"));

        if (warehouseItem.getQuantity() < item.getQuantity()) throw new Exception("Insufficient stock in warehouse");

        warehouseItem.setQuantity(warehouseItem.getQuantity() - item.getQuantity());
        campaignItem.setReceivedQuantity(campaignItem.getReceivedQuantity() + item.getQuantity());

        List<Item> neededItems = campaign.getNeededItems();
        boolean campaignCompleted = true;
        for (Item i : neededItems){
            if (i.getTargetQuantity() != i.getReceivedQuantity()){
                campaignCompleted = false;
                break;
            }
        }
        if (campaignCompleted){
            campaign.setCampaignStatus(CampaignStatus.COMPLETED);
            em.merge(campaign);
        }


        em.merge(campaignItem);
        em.merge(warehouseItem);

        if (warehouseItem.getQuantity() == 0){
            notificationProducer.sendNotification("ITEM_STOCK_FINISHED","the items quantity is now 0",userId);
        }

    }

    public List<Warehouse> viewWarehouses(long userId)throws Exception{
        User user = em.find(User.class,userId);
        if (user == null)throw new Exception("user not found");
        return user.getWarehouses();

    }
}
