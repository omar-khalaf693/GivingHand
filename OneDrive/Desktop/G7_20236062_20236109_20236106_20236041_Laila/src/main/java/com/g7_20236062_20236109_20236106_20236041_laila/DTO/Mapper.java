package com.g7_20236062_20236109_20236106_20236041_laila.DTO;

import com.g7_20236062_20236109_20236106_20236041_laila.model.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class Mapper {

    public static ItemDTO toItemDTO(Item item) {
        ItemDTO dto = new ItemDTO();
        dto.id = item.getId();
        dto.name = item.getName();
        dto.targetQuantity = item.getTargetQuantity();
        dto.receivedQuantity = item.getReceivedQuantity();
        return dto;
    }

    public static CampaignDTO toCampaignDTO(Campaign campaign) {
        CampaignDTO dto = new CampaignDTO();
        dto.id = campaign.getId();
        dto.title = campaign.getTitle();
        dto.description = campaign.getDescription();
        dto.category = campaign.getCategory();
        dto.status = campaign.getCampaignStatus().name();
        dto.userId = campaign.getUser().getId();
        dto.neededItems = campaign.getNeededItems() == null ? Collections.emptyList() :
                campaign.getNeededItems().stream()
                .map(Mapper::toItemDTO)
                .collect(Collectors.toList());
        dto.donations = campaign.getDonations() == null ? Collections.emptyList() :
                campaign.getDonations().stream()
                .map(Mapper::toDonationDTO)
                .collect(Collectors.toList());
        return dto;
    }

    public static UserDTO toUserDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.id = user.getId();
        dto.name = user.getName();
        dto.email = user.getEmail();
        dto.bio = user.getBio();
        dto.role = user.getUserRole().name();
        dto.campaigns = user.getCampaigns() == null ? Collections.emptyList() :
                user.getCampaigns().stream()
                .map(Mapper::toCampaignDTO)
                .collect(Collectors.toList());
        dto.donations = user.getDonations() == null ? Collections.emptyList() :
                user.getDonations().stream()
                .filter(donation -> donation.getDonationStatus() == DonationStatus.DISTRIBUTED)
                .map(Mapper::toDonationDTO)
                .collect(Collectors.toList());
        return dto;
    }
    public static DonationDTO toDonationDTO(Donation donation) {
        DonationDTO dto = new DonationDTO();
        dto.id = donation.getId();
        dto.quantity = donation.getQuantity();
        dto.status = donation.getDonationStatus().name();
        dto.itemName = donation.getItem().getName();
        dto.campaignId = donation.getCampaign().getId();
        dto.userId = donation.getUser().getId();
        return dto;
    }

    public static InventoryItemDTO toInventoryItemDTO(InventoryItem item) {
        InventoryItemDTO dto = new InventoryItemDTO();
        dto.id = item.getId();
        dto.name = item.getName();
        dto.category = item.getCategory();
        dto.quantity = item.getQuantity();
        return dto;
    }

    public static WarehouseDTO toWarehouseDTO(Warehouse warehouse) {
        WarehouseDTO dto = new WarehouseDTO();
        dto.id = warehouse.getId();
        dto.userId = warehouse.getUser().getId();
        dto.items = warehouse.getItems() == null ? Collections.emptyList() :
                warehouse.getItems().stream()
                .map(Mapper::toInventoryItemDTO)
                .collect(Collectors.toList());
        return dto;
    }
    public static List<WarehouseDTO> toWarehouseDTOS(List<Warehouse> warehouses) {
        List<WarehouseDTO> warehouseDTOS= new ArrayList<>();
        for (Warehouse warehouse : warehouses){
            WarehouseDTO dto = toWarehouseDTO(warehouse);
          warehouseDTOS.add(dto);
      }
          return warehouseDTOS;
    }
    public static NotificationDTO toNotificationDTO(Notification n) {
        NotificationDTO dto = new NotificationDTO();
        dto.eventType = n.getEventType();
        dto.message = n.getMessage();
        dto.timeStamp = n.getLocalDateTime();
        return dto;
    }
}