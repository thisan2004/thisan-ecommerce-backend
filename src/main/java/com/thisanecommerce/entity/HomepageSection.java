package com.thisanecommerce.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "homepage_sections")
public class HomepageSection extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "section_key", nullable = false, unique = true, length = 80)
    private String sectionKey;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;

    @Column(nullable = false)
    private boolean visible = true;

    @Column(name = "item_limit", nullable = false)
    private Integer itemLimit = 8;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSectionKey() { return sectionKey; }
    public void setSectionKey(String sectionKey) { this.sectionKey = sectionKey; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }

    public boolean isVisible() { return visible; }
    public void setVisible(boolean visible) { this.visible = visible; }

    public Integer getItemLimit() { return itemLimit; }
    public void setItemLimit(Integer itemLimit) { this.itemLimit = itemLimit; }
}