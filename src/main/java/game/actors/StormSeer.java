package game.actors;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.positions.GameMap;
import game.api.DialogueService;
import game.api.GeminiDialogueService;
import game.weather.ApiWeatherBase;
import game.weather.WeatherController;
import game.weather.WeatherEffect;
import edu.monash.fit2099.engine.actions.DoNothingAction;
import game.actions.TalkToAction; // REQ5: Updated import path

/**
 * REQ5: The Storm Seer NPC ('§').
 *
 * A mystical NPC who observes the weather. When spoken to by the player,
 * this NPC uses the Gemini API (via DialogueService) to provide a
 * cryptic monologue based on the current API-driven weather.
 */
public class StormSeer extends Actor {

    private final DialogueService dialogueService;
    private final WeatherController weatherController;

    /**
     * Constructor for the StormSeer.
     *
     * @param weatherController A reference to the game's global WeatherController.
     * This is used to read the current weather state.
     */
    public StormSeer(WeatherController weatherController) {
        super("Storm Seer", '§', 99999); // Name, Display Char, Hitpoints
        // DIP: Depend on the interface, not the concrete class
        this.dialogueService = new GeminiDialogueService();
        this.weatherController = weatherController;
    }

    /**
     * The StormSeer does not move or attack. He just observes.
     * Returns a DoNothingAction.
     */
    @Override
    public Action playTurn(ActionList actions, Action lastAction, GameMap map, Display display) {
        // The Seer is passive and does not take actions on his own.
        return new DoNothingAction();
    }

    /**
     * Defines the actions other actors (like the Player) can perform on the StormSeer.
     */
    @Override
    public ActionList allowableActions(Actor otherActor, String direction, GameMap map) {
        ActionList actions = new ActionList();

        // Check the current weather from the controller
        WeatherEffect current = weatherController.getCurrentWeather();

        // Only allow "TalkToAction" if the current weather is API-controlled
        if (current.isApiControlled()) {
            // Cast to ApiWeatherBase to access temp/description
            actions.add(new TalkToAction(this, (ApiWeatherBase) current));
        }

        return actions;
    }

    /**
     * Called by TalkToAction to get the AI-generated monologue.
     * This method delegates the call to the DialogueService.
     *
     * @param weather The current API weather effect.
     * @return The AI-generated monologue string.
     */
    public String getMonologue(ApiWeatherBase weather) {
        // Get the raw data from the weather effect
        String description = weather.getDescription();
        double temperature = weather.getTemperature();

        // Call the API service
        return dialogueService.getStormSeerMonologue(description, temperature);
    }
}