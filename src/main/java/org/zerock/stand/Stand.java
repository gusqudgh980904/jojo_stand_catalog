package org.zerock.stand;

import jakarta.persistence.*;

@Entity
@Table(name = "stands")
public class Stand {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 80)
    private String name;
    @Column(name = "stand_user", nullable = false, length = 80)
    private String userName;
    @Column(name = "story_part", nullable = false)
    private int storyPart;
    @Column(nullable = false, length = 2000)
    private String ability;
    @Column(name = "image_filename", length = 100)
    private String imageFilename;

    protected Stand() {}

    public Stand(String name, String userName, int storyPart, String ability) {
        revise(name, userName, storyPart, ability);
    }

    public void revise(String name, String userName, int storyPart, String ability) {
        this.name = name;
        this.userName = userName;
        this.storyPart = storyPart;
        this.ability = ability;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getUserName() { return userName; }
    public int getStoryPart() { return storyPart; }
    public String getAbility() { return ability; }
    public String getImageFilename() { return imageFilename; }

    public void changeImage(String filename) {
        this.imageFilename = filename;
    }
}
