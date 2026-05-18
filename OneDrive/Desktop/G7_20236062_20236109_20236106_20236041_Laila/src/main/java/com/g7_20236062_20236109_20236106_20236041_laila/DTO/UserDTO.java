package com.g7_20236062_20236109_20236106_20236041_laila.DTO;

import com.g7_20236062_20236109_20236106_20236041_laila.model.Donation;

import java.util.List;

public class UserDTO {
        public long id;
        public String name;
        public String email;
        public String bio;
        public String role;
        public List<CampaignDTO> campaigns;
        public List<DonationDTO> donations;

}
