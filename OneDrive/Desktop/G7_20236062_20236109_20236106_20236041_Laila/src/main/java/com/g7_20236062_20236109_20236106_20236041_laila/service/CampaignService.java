package com.g7_20236062_20236109_20236106_20236041_laila.service;

import com.g7_20236062_20236109_20236106_20236041_laila.model.*;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

@Stateless
public class CampaignService {
    @PersistenceContext(unitName = "PU")
    private EntityManager em;
    
    public Campaign createCampaign(long userId , Campaign campaign) throws Exception {
        User u = em.find(User.class, userId);
        if (u == null){
            throw new Exception("user not found");
        }
        if (u.getUserRole() != UserRole.ORGANIZATION){
            throw new Exception("not authorized");
        }
        long count = em.createQuery("select count(c) from Campaign c where c.title = :title and c.user.id = :userId", long.class)
                .setParameter("title", campaign.getTitle())
                .setParameter("userId", userId)
                .getSingleResult();
        if (count > 0){
            throw new Exception("You already have a campaign with this title");
        }
        if (campaign.getNeededItems() != null){
            for (Item item : campaign.getNeededItems()){
                item.setCampaign(campaign);
            }
        }
        campaign.setUser(u);
        em.merge(u);
        em.persist(campaign);
        return campaign;
    }

    public Campaign updateCampaignStatus(long campaignId,long userId ,CampaignStatus newStatus) throws Exception {

        Campaign campaign = em.find(Campaign.class , campaignId);
        if (campaign == null){
            throw new Exception("campaign not found");
        }
        if (campaign.getUser().getId() != userId){
            throw new Exception("Not authorized to update this campaign");
        }
        if (newStatus != null){
            campaign.setCampaignStatus(newStatus);
        }
        em.merge(campaign);
        return campaign;
    }

    public Campaign updateNeededList(long campaignId,long userId , List<Item> updatedList) throws Exception {
        Campaign campaign = em.find(Campaign.class , campaignId);
        if (campaign == null){
            throw new Exception("campaign not found");
        }
        if (campaign.getUser().getId() != userId){
            throw new Exception("Not authorized to update this campaign");
        }
        campaign.getNeededItems().clear();
        if (updatedList != null){
           for (Item item : updatedList){
               item.setCampaign(campaign);
               campaign.getNeededItems().add(item);
           }
        }
        em.merge(campaign);
        return campaign;
    }

    public List<Campaign> getAllOpenCampaignsByCategory(String Category){

        List<Campaign> campaigns = em.createQuery("select c from Campaign c where c.campaignStatus = :status and c.category = :category" , Campaign.class)
                .setParameter("category" , Category)
                .setParameter("status" , CampaignStatus.OPEN)
                .getResultList();
        return campaigns;

    }

    public List<Campaign> getAllOpenCampaigns(){
        List<Campaign> campaigns = em.createQuery("select c from Campaign c where c.campaignStatus = :status" , Campaign.class)
                .setParameter("status" , CampaignStatus.OPEN)
                .getResultList();
        return campaigns;
    }


}
