package ehacks._6.server.lib;

import java.util.List;
import java.util.Optional;

import ehacks._6.server.entity.Registration;
import ehacks._6.server.repository.RegistrationRepository;

public class UserAltName {
    private final RegistrationRepository registrationRepository;
    private final List<String> animals = List.of("cat", "cow", "crow", "dog", "dove", "dragon", "fish", "frog", "hippo",
            "horse", "kiwi", "locust", "mosquito", "otter", "shrimp", "spider", "worm");
    private final List<ColorPair> colorPairs = List.of(
            new ColorPair("red", "black", "#FF0000", "#000000"),
            new ColorPair("blue", "white", "#0000FF", "#FFFFFF"),
            new ColorPair("green", "yellow", "#008000", "#FFFF00"),
            new ColorPair("purple", "orange", "#800080", "#FFA500"),
            new ColorPair("pink", "gray", "#FFC0CB", "#808080"),
            new ColorPair("cyan", "magenta", "#00FFFF", "#FF00FF"),
            new ColorPair("teal", "navy", "#008080", "#000080"),
            new ColorPair("lime", "maroon", "#00FF00", "#800000"),
            new ColorPair("indigo", "violet", "#4B0082", "#EE82EE"),
            new ColorPair("gold", "silver", "#FFD700", "#C0C0C0"),
            new ColorPair("bronze", "peach", "#CD7F32", "#FFE5B4"),
            new ColorPair("amber", "ivory", "#FFBF00", "#FFFFF0"),
            new ColorPair("coral", "turquoise", "#FF7F50", "#40E0D0"),
            new ColorPair("olive", "chocolate", "#808000", "#D2691E"),
            new ColorPair("salmon", "plum", "#FA8072", "#DDA0DD"),
            new ColorPair("orchid", "jade", "#DA70D6", "#00A86B"),
            new ColorPair("sapphire", "emerald", "#0F52BA", "#50C878"));

    private String animal = null;
    private ColorPair colorPair = null;
    private String imageUrl = null;

    public String getAnimal() {
        return animal;
    }

    private void setAnimal(String animal) {
        this.animal = animal;
    }

    public ColorPair getColorPair() {
        return colorPair;
    }

    private void setColorPair(ColorPair colorPair) {
        this.colorPair = colorPair;
    }

    public String getAltName() {
        return colorPair.foreground + " " + animal;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    private void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    private int testNum = 0;

    private void generateName() {

        int animalIndex = (int) (Math.random() * animals.size());
        int colorIndex = (int) (Math.random() * colorPairs.size());
        if (testNum > 100) {
            // fail-safe to prevent infinite recursion
            throw new RuntimeException("Failed to generate unique alt name after 100 attempts");
        }
        if (testNum == 0) {
            setAnimal(animals.get(13));
            setColorPair(colorPairs.get(7));
        } else {
            setAnimal(animals.get(animalIndex));
            setColorPair(colorPairs.get(colorIndex));
        }
        setImageUrl("/assets/animal_icons/" + getAnimal() + "-solid-full.svg");
        // check for duplicates in db
        if (registrationRepository != null) {
            Optional<Registration> existing = registrationRepository.findByAltName(getAltName());
            if (existing.isPresent()) {
                // recursively generate a new name
                System.out.println("Duplicate alt name found: " + getAltName() + ", regenerating...");
                testNum++;
                generateName();
            } else {
                testNum = 0;
            }
        }
    }

    public UserAltName(RegistrationRepository registrationRepository) {
        this.registrationRepository = registrationRepository;
        generateName();
    }

}
