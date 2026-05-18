package com.g7_20236062_20236109_20236106_20236041_laila.DTO;

import java.util.List;

public class CampaignDTO {
    public long id;
    public String title;
    public String description;
    public String category;
    public String status;
    public List<ItemDTO> neededItems;
    public List<DonationDTO> donations;
    public long userId;
}
