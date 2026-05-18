package com.g7_20236062_20236109_20236106_20236041_laila.model;

import jakarta.json.bind.annotation.JsonbTransient;
import jakarta.persistence.*;

import java.io.Serializable;
import java.util.List;

@Entity
@Table(name = "Campaigns")
public class Campaign {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "campaign_id")
    private long id;

    private String title;
    private String description;
    private String category;

    @Enumerated(EnumType.STRING)
    private CampaignStatus campaignStatus = CampaignStatus.OPEN;


    @OneToMany(mappedBy = "campaign" ,fetch = FetchType.EAGER,cascade = CascadeType.ALL , orphanRemoval = true)
    private List<Item> neededItems;

    @ManyToOne
    @JoinColumn(name = "organization_id")
    private User user;

    @OneToMany(mappedBy = "campaign" , fetch = FetchType.EAGER )
    private List<Donation> donations;



    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }


    public List<Item> getNeededItems() {
        return neededItems;
    }

    public void setNeededItems(List<Item> neededItems) {
        this.neededItems = neededItems;
    }

    public CampaignStatus getCampaignStatus() {
        return campaignStatus;
    }

    public void setCampaignStatus(CampaignStatus campaignStatus) {
        this.campaignStatus = campaignStatus;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<Donation> getDonations() {
        return donations;
    }

    public void setDonations(List<Donation> donations) {
        this.donations = donations;
    }
}
