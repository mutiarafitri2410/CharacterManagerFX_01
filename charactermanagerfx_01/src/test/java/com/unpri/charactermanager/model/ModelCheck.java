package com.unpri.charactermanager.model;

public class ModelCheck {

    public static void main(String[] args) {

        CharacterManager manager = new CharacterManager();

        manager.addCharacter(
                new Character("Arjuna", CharacterType.WARRIOR, 5));

        manager.addCharacter(
                new Character("Merlin", CharacterType.MAGE, 3));

        System.out.println("Total: " + manager.getTotalCharacters());
        System.out.println("Rata-rata: " + manager.getAverageLevel());
        System.out.println("Nama Arjuna tersedia: "
                + manager.isNameTaken("Arjuna"));
        System.out.println("Nama Gandalf tersedia: "
                + manager.isNameTaken("Gandalf"));
    }
}