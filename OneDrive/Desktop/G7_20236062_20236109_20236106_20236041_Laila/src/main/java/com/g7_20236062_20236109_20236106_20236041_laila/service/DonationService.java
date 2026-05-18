package com.g7_20236062_20236109_20236106_20236041_laila.service;

import com.g7_20236062_20236109_20236106_20236041_laila.model.*;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Stateless
public class DonationService {
    @PersistenceContext(unitName = "PU")
    private EntityManager em;

    @Inject
    private WarehouseService warehouseService;

    @Inject
    private NotificationProducer notificationProducer;

    public Donation commitDonation(long userId,long campaignId , String itemName , int quantity)throws Exception{

        if (quantity<0) throw new Exception("quantity must be positive");

        User user = em.find(User.class , userId);
        if (user == null) throw new Exception("user not found");
        if (user.getUserRole() != UserRole.DONOR) throw new Exception("Only donors can commit");

        Campaign campaign = em.find(Campaign.class,campaignId);
        if (campaign == null) throw new Exception("campaign not found");
        if (campaign.getCampaignStatus() != CampaignStatus.OPEN) throw new Exception("campaign is not open");


        Item item = campaign.getNeededItems().stream()
                .filter(i -> i.getName().equalsIgnoreCase(itemName))
                .findFirst()
                .orElseThrow(() -> new Exception("Item not found in campaign need list"));
        Donation donation = new Donation();
        donation.setUser(user);
        donation.setCampaign(campaign);
        donation.setQuantity(quantity);
        donation.setItem(item);

        em.persist(donation);
        return donation;


    }
    public Donation editDonation(long donationId , long userId,int newQuantity)throws Exception{
        if (newQuantity < 0) throw new Exception("quantity must be positve");
        Donation donation = em.find(Donation.class,donationId);
        if (donation == null) throw new Exception("Donation not found");
        if (donation.getUser().getId() != userId) throw new Exception("Not authorized");
        if (donation.getDonationStatus() != DonationStatus.COMMITED) throw new Exception("Cannot edit donation that has been received");

        donation.setQuantity(newQuantity);
        em.merge(donation);
        return donation;
    }
    public void cancelCommitment(long donationId , long userId) throws Exception {
        Donation donation = em.find(Donation.class, donationId);
        if (donation == null) throw new Exception("Donation not found");
        if (donation.getDonationStatus() != DonationStatus.COMMITED) throw new Exception("Cannot cancel donation that has already been received");
        if (donation.getUser().getId() != userId) throw new Exception("not authorized");
        donation.getUser().getDonations().remove(donation);
        donation.getCampaign().getDonations().remove(donation);
        donation.getItem().getDonations().remove(donation);
        em.remove(em.merge(donation));

    }
    public Donation updateDonationStatus(long donationId, long userId, DonationStatus newStatus) throws Exception {
        Donation donation = em.find(Donation.class, donationId);
        if (donation == null) throw new Exception("Donation not found");
        if (donation.getCampaign().getUser().getId() != userId) throw new Exception("only the owner of the campaign is authorized");

        // enforce lifecycle order — can't go backwards
        if (donation.getDonationStatus() == DonationStatus.DISTRIBUTED) throw new Exception("Donation already distributed");
        if (donation.getDonationStatus() == DonationStatus.RECEIVED && newStatus == DonationStatus.COMMITED)
            throw new Exception("Cannot revert donation status");

        if (newStatus == DonationStatus.RECEIVED){
            notificationProducer.sendNotification("DONATION_RECEIVED","donation is received" , donation.getUser().getId());

            User user = em.find(User.class,userId);
            Item item = donation.getItem();
            InventoryItem item2 = new InventoryItem();
            item2.setName(item.getName());
            item2.setQuantity(donation.getQuantity());
            item2.setCategory("unkown");
            warehouseService.addItem(user.getWarehouses().get(0).getId(),userId,item2);
        }

        if (newStatus == DonationStatus.DISTRIBUTED) {
            User user = em.find(User.class,userId);
            Item item = donation.getItem();
            InventoryItem item2 = new InventoryItem();
            item2.setName(item.getName());
            item2.setQuantity(donation.getQuantity());
            item2.setCategory("unkown");
            warehouseService.allocateItem(user.getWarehouses().get(0).getId(),donation.getCampaign().getId(),userId,item2);
        }
        donation.setDonationStatus(newStatus);
        em.merge(donation);
        return donation;
    }

}

