-- Respawn catalog expansion: 212 products added to the original 62.
-- Safe to run more than once: rows that already exist (same name and category) are skipped.
-- Never deletes anything, and never edits the original 62 products, users, carts or orders. No schema changes.
-- Run AFTER create_database_videogamestore.sql:
--   mysql --default-character-set=utf8mb4 -u root -p videogamestore < expand_catalog_videogamestore.sql

USE videogamestore;
SET NAMES utf8mb4;

DROP TEMPORARY TABLE IF EXISTS seed_categories;
DROP TEMPORARY TABLE IF EXISTS seed_products;

-- LIKE copies each table's own column types and collation.
CREATE TEMPORARY TABLE seed_categories LIKE categories;
CREATE TEMPORARY TABLE seed_products LIKE products;
ALTER TABLE seed_products ADD COLUMN category_name VARCHAR(100) NOT NULL;

START TRANSACTION;

-- "Controllers & Accessories" uses the existing "Gaming Accessories" category,
-- because the storefront looks that name up in js/application.js.
INSERT INTO seed_categories (name, description) VALUES
    ('Handheld Games', 'Cartridges and discs for Game Boy, GBA, DS, 3DS, PSP and PS Vita.'),
    ('Consoles', 'Home consoles from the SNES to the current generation.'),
    ('Handheld Consoles', 'Portable systems from the original Game Boy onward.'),
    ('Figurines & Collectibles', 'amiibo, Pokémon figures, Nendoroids and Funko Pops.'),
    ('Trading Cards', 'Booster packs and boxes for Pokémon and Magic: The Gathering.');

INSERT INTO categories (name, description)
SELECT s.name, s.description
FROM seed_categories s
LEFT JOIN categories c ON c.name = s.name
WHERE c.category_id IS NULL
ORDER BY s.category_id;

-- Console Games (100)
INSERT INTO seed_products (name, price, category_name, category_id, description, subcategory, image_url, stock, featured) VALUES
    ('Super Mario World (SNES)', 34.99, 'Console Games', 0, 'Mario and Yoshi set out across Dinosaur Land.', 'Adventure', 'super-mario-world-snes.webp', 3, 0),
    ('The Legend of Zelda: A Link to the Past (SNES)', 49.99, 'Console Games', 0, 'Link travels between the Light and Dark Worlds.', 'Adventure', 'the-legend-of-zelda-a-link-to-the-past-snes.webp', 3, 1),
    ('Super Metroid (SNES)', 69.99, 'Console Games', 0, 'Samus returns to planet Zebes to recover the last Metroid.', 'Action', 'super-metroid-snes.webp', 3, 0),
    ('Chrono Trigger (SNES)', 219.99, 'Console Games', 0, 'A time-travel adventure from the makers of Final Fantasy and Dragon Quest.', 'RPG', 'chrono-trigger-snes.webp', 3, 0),
    ('Final Fantasy III (SNES)', 74.99, 'Console Games', 0, 'The game known as Final Fantasy VI in Japan, under its original US title.', 'RPG', 'final-fantasy-iii-snes.webp', 3, 0),
    ('Donkey Kong Country (SNES)', 27.99, 'Console Games', 0, 'Donkey and Diddy Kong fight to win back their banana hoard.', 'Adventure', 'donkey-kong-country-snes.webp', 3, 0),
    ('Super Mario Kart (SNES)', 39.99, 'Console Games', 0, 'The first Mario Kart.', 'Racing', 'super-mario-kart-snes.webp', 3, 0),
    ('Super Mario RPG: Legend of the Seven Stars (SNES)', 69.99, 'Console Games', 0, 'Mario''s first role-playing game.', 'RPG', 'super-mario-rpg-legend-of-the-seven-stars-snes.webp', 3, 0),
    ('EarthBound (SNES)', 349.99, 'Console Games', 0, 'Ness and friends face Giygas in a modern-day RPG.', 'RPG', 'earthbound-snes.webp', 3, 0),
    ('Mega Man X (SNES)', 39.99, 'Console Games', 0, 'X hunts Mavericks in the first game of the X series.', 'Action', 'mega-man-x-snes.webp', 3, 0),
    ('Kirby Super Star (SNES)', 59.99, 'Console Games', 0, 'Several Kirby games in one cartridge, with two-player co-op.', 'Adventure', 'kirby-super-star-snes.webp', 3, 0),
    ('Super Mario 64 (N64)', 39.99, 'Console Games', 0, 'Mario''s first 3D adventure, inside Peach''s castle.', 'Adventure', 'super-mario-64-n64.webp', 4, 0),
    ('The Legend of Zelda: Ocarina of Time (N64)', 44.99, 'Console Games', 0, 'Link travels through time to stop Ganondorf.', 'Adventure', 'the-legend-of-zelda-ocarina-of-time-n64.webp', 4, 1),
    ('The Legend of Zelda: Majora''s Mask (N64)', 59.99, 'Console Games', 0, 'Save Termina before the moon falls in three days.', 'Adventure', 'the-legend-of-zelda-majoras-mask-n64.webp', 4, 0),
    ('Mario Kart 64 (N64)', 49.99, 'Console Games', 0, 'Four-player kart racing on 3D tracks.', 'Racing', 'mario-kart-64-n64.webp', 4, 0),
    ('GoldenEye 007 (N64)', 34.99, 'Console Games', 0, 'James Bond shooter famous for split-screen multiplayer.', 'Shooter', 'goldeneye-007-n64.webp', 4, 0),
    ('Super Smash Bros. (N64)', 54.99, 'Console Games', 0, 'The first Smash Bros., with 12 Nintendo fighters.', 'Fighting', 'super-smash-bros-n64.webp', 4, 0),
    ('Banjo-Kazooie (N64)', 34.99, 'Console Games', 0, 'A bear and a bird take on the witch Gruntilda.', 'Adventure', 'banjo-kazooie-n64.webp', 4, 0),
    ('Paper Mario (N64)', 74.99, 'Console Games', 0, 'Mario in a storybook world made of paper.', 'RPG', 'paper-mario-n64.webp', 4, 0),
    ('Pokémon Stadium (N64)', 39.99, 'Console Games', 0, 'Battle in 3D with Pokémon from Red, Blue and Yellow.', 'Strategy', 'pokemon-stadium-n64.webp', 4, 0),
    ('Pokémon Stadium 2 (N64)', 69.99, 'Console Games', 0, '3D battles with Pokémon from Gold, Silver and Crystal.', 'Strategy', 'pokemon-stadium-2-n64.webp', 4, 0),
    ('Pokémon Snap (N64)', 24.99, 'Console Games', 0, 'Photograph wild Pokémon in their habitats.', 'Simulation', 'pokemon-snap-n64.webp', 4, 0),
    ('Super Smash Bros. Melee (GameCube)', 64.99, 'Console Games', 0, 'Fast platform fighting with a loyal tournament scene.', 'Fighting', 'super-smash-bros-melee-gamecube.webp', 4, 1),
    ('The Legend of Zelda: The Wind Waker (GameCube)', 54.99, 'Console Games', 0, 'Link sails the Great Sea in a cel-shaded world.', 'Adventure', 'the-legend-of-zelda-the-wind-waker-gamecube.webp', 4, 0),
    ('Metroid Prime (GameCube)', 34.99, 'Console Games', 0, 'Samus explores Tallon IV in first person.', 'Shooter', 'metroid-prime-gamecube.webp', 4, 0),
    ('Mario Kart: Double Dash!! (GameCube)', 64.99, 'Console Games', 0, 'Kart racing with two characters in every kart.', 'Racing', 'mario-kart-double-dash-gamecube.webp', 4, 0),
    ('Super Mario Sunshine (GameCube)', 54.99, 'Console Games', 0, 'Mario cleans up Isle Delfino with a water pack.', 'Adventure', 'super-mario-sunshine-gamecube.webp', 4, 0),
    ('Luigi''s Mansion (GameCube)', 54.99, 'Console Games', 0, 'Luigi hunts ghosts to rescue his brother.', 'Adventure', 'luigis-mansion-gamecube.webp', 4, 0),
    ('Paper Mario: The Thousand-Year Door (GameCube)', 94.99, 'Console Games', 0, 'Mario hunts for treasure around Rogueport.', 'RPG', 'paper-mario-the-thousand-year-door-gamecube.webp', 4, 0),
    ('Pokémon Colosseum (GameCube)', 99.99, 'Console Games', 0, 'Rescue Shadow Pokémon in the Orre region.', 'RPG', 'pokemon-colosseum-gamecube.webp', 4, 0),
    ('Pokémon XD: Gale of Darkness (GameCube)', 179.99, 'Console Games', 0, 'Return to Orre and face Shadow Lugia.', 'RPG', 'pokemon-xd-gale-of-darkness-gamecube.webp', 4, 0),
    ('Sonic Adventure 2: Battle (GameCube)', 39.99, 'Console Games', 0, 'Choose the Hero or Dark story, with two-player battles.', 'Adventure', 'sonic-adventure-2-battle-gamecube.webp', 4, 0),
    ('Super Mario Galaxy (Wii)', 24.99, 'Console Games', 0, 'Mario travels between small planets with their own gravity.', 'Adventure', 'super-mario-galaxy-wii.webp', 6, 0),
    ('Mario Kart Wii (Wii)', 34.99, 'Console Games', 0, 'Kart racing with bikes and up to 12 racers.', 'Racing', 'mario-kart-wii-wii.webp', 6, 0),
    ('Super Smash Bros. Brawl (Wii)', 24.99, 'Console Games', 0, 'The Smash Bros. that added Snake and Sonic.', 'Fighting', 'super-smash-bros-brawl-wii.webp', 6, 0),
    ('The Legend of Zelda: Skyward Sword (Wii)', 24.99, 'Console Games', 0, 'The story of the Master Sword''s creation.', 'Adventure', 'the-legend-of-zelda-skyward-sword-wii.webp', 6, 0),
    ('Pokémon Battle Revolution (Wii)', 39.99, 'Console Games', 0, '3D battles with Pokémon from Diamond and Pearl.', 'Strategy', 'pokemon-battle-revolution-wii.webp', 6, 0),
    ('Mario Kart 8 (Wii U)', 14.99, 'Console Games', 0, 'Anti-gravity kart racing in HD.', 'Racing', 'mario-kart-8-wii-u.webp', 6, 0),
    ('Super Mario 3D World (Wii U)', 14.99, 'Console Games', 0, 'Four-player co-op platforming with cat suits.', 'Adventure', 'super-mario-3d-world-wii-u.webp', 6, 0),
    ('Pokkén Tournament (Wii U)', 14.99, 'Console Games', 0, 'Arena fighting with Pokémon.', 'Fighting', 'pokken-tournament-wii-u.webp', 6, 0),
    ('The Legend of Zelda: Tears of the Kingdom (Switch)', 69.99, 'Console Games', 0, 'Link explores Hyrule''s skies and depths.', 'Adventure', 'the-legend-of-zelda-tears-of-the-kingdom-switch.webp', 25, 1),
    ('Super Smash Bros. Ultimate (Switch)', 59.99, 'Console Games', 0, 'Every past Smash Bros. fighter in one game.', 'Fighting', 'super-smash-bros-ultimate-switch.webp', 25, 0),
    ('Pokémon Scarlet (Switch)', 59.99, 'Console Games', 0, 'Open-world Pokémon in the Paldea region.', 'RPG', 'pokemon-scarlet-switch.webp', 25, 0),
    ('Pokémon Violet (Switch)', 59.99, 'Console Games', 0, 'Open-world Pokémon in the Paldea region.', 'RPG', 'pokemon-violet-switch.webp', 25, 0),
    ('Pokémon Legends: Arceus (Switch)', 59.99, 'Console Games', 0, 'Build the first Pokédex in ancient Sinnoh.', 'RPG', 'pokemon-legends-arceus-switch.webp', 25, 0),
    ('Pokémon: Let''s Go, Pikachu! (Switch)', 59.99, 'Console Games', 0, 'A return to Kanto with Pikachu as your partner.', 'RPG', 'pokemon-lets-go-pikachu-switch.webp', 25, 0),
    ('Super Mario Bros. Wonder (Switch)', 59.99, 'Console Games', 0, 'Side-scrolling Mario in the Flower Kingdom.', 'Adventure', 'super-mario-bros-wonder-switch.webp', 25, 0),
    ('Splatoon 3 (Switch)', 59.99, 'Console Games', 0, 'Ink battles in the city of Splatsville.', 'Shooter', 'splatoon-3-switch.webp', 25, 0),
    ('Donkey Kong Bananza (Switch 2)', 69.99, 'Console Games', 0, 'Donkey Kong and Pauline smash their way underground.', 'Adventure', 'donkey-kong-bananza-switch-2.webp', 25, 0),
    ('Pokémon Legends: Z-A - Nintendo Switch 2 Edition (Switch 2)', 69.99, 'Console Games', 0, 'Real-time Pokémon battles in Lumiose City.', 'RPG', 'pokemon-legends-z-a-nintendo-switch-2-edition-switch-2.webp', 25, 0),
    ('Metroid Prime 4: Beyond - Nintendo Switch 2 Edition (Switch 2)', 69.99, 'Console Games', 0, 'Samus explores the planet Viewros.', 'Shooter', 'metroid-prime-4-beyond-nintendo-switch-2-edition-switch-2.webp', 25, 0),
    ('Final Fantasy VII (PS1)', 39.99, 'Console Games', 0, 'Cloud and Avalanche take on Shinra.', 'RPG', 'final-fantasy-vii-ps1.webp', 4, 1),
    ('Final Fantasy VIII (PS1)', 19.99, 'Console Games', 0, 'Squall and the mercenaries of SeeD.', 'RPG', 'final-fantasy-viii-ps1.webp', 4, 0),
    ('Final Fantasy IX (PS1)', 29.99, 'Console Games', 0, 'Zidane, Vivi and Princess Garnet cross the Mist Continent.', 'RPG', 'final-fantasy-ix-ps1.webp', 4, 0),
    ('Metal Gear Solid (PS1)', 34.99, 'Console Games', 0, 'Solid Snake infiltrates Shadow Moses Island.', 'Action', 'metal-gear-solid-ps1.webp', 4, 0),
    ('Crash Bandicoot (PS1)', 24.99, 'Console Games', 0, 'Crash''s first run through the Wumpa Islands.', 'Adventure', 'crash-bandicoot-ps1.webp', 4, 0),
    ('Spyro the Dragon (PS1)', 24.99, 'Console Games', 0, 'Spyro frees his fellow dragons from Gnasty Gnorc.', 'Adventure', 'spyro-the-dragon-ps1.webp', 4, 0),
    ('Castlevania: Symphony of the Night (PS1)', 149.99, 'Console Games', 0, 'Alucard explores Dracula''s castle.', 'Action', 'castlevania-symphony-of-the-night-ps1.webp', 4, 0),
    ('Resident Evil 2 (PS1)', 49.99, 'Console Games', 0, 'Leon and Claire escape Raccoon City.', 'Action', 'resident-evil-2-ps1.webp', 4, 0),
    ('Tekken 3 (PS1)', 29.99, 'Console Games', 0, '3D fighting that introduced Jin and Hwoarang.', 'Fighting', 'tekken-3-ps1.webp', 4, 0),
    ('Final Fantasy X (PS2)', 14.99, 'Console Games', 0, 'Tidus and Yuna journey across Spira.', 'RPG', 'final-fantasy-x-ps2.webp', 6, 0),
    ('Final Fantasy XII (PS2)', 14.99, 'Console Games', 0, 'Vaan and Princess Ashe in the world of Ivalice.', 'RPG', 'final-fantasy-xii-ps2.webp', 6, 0),
    ('Kingdom Hearts (PS2)', 14.99, 'Console Games', 0, 'Sora travels Disney worlds with Donald and Goofy.', 'RPG', 'kingdom-hearts-ps2.webp', 6, 1),
    ('Kingdom Hearts II (PS2)', 14.99, 'Console Games', 0, 'Sora faces Organization XIII.', 'RPG', 'kingdom-hearts-ii-ps2.webp', 6, 0),
    ('God of War (PS2)', 14.99, 'Console Games', 0, 'The original 2005 game. Kratos takes on Ares.', 'Action', 'god-of-war-ps2.webp', 6, 0),
    ('God of War II (PS2)', 14.99, 'Console Games', 0, 'Kratos sets out to change his fate.', 'Action', 'god-of-war-ii-ps2.webp', 6, 0),
    ('Persona 3 FES (PS2)', 49.99, 'Console Games', 0, 'Persona 3 with an added epilogue, The Answer.', 'RPG', 'persona-3-fes-ps2.webp', 6, 0),
    ('Persona 4 (PS2)', 44.99, 'Console Games', 0, 'Students investigate murders in the town of Inaba.', 'RPG', 'persona-4-ps2.webp', 6, 0),
    ('Shadow of the Colossus (PS2)', 19.99, 'Console Games', 0, 'Sixteen giants stand between Wander and his wish.', 'Adventure', 'shadow-of-the-colossus-ps2.webp', 6, 0),
    ('Silent Hill 2 (PS2)', 119.99, 'Console Games', 0, 'James searches for his late wife in a foggy town.', 'Action', 'silent-hill-2-ps2.webp', 6, 0),
    ('Katamari Damacy (PS2)', 24.99, 'Console Games', 0, 'Roll up everything to rebuild the stars.', 'Puzzle', 'katamari-damacy-ps2.webp', 6, 0),
    ('The Last of Us (PS3)', 14.99, 'Console Games', 0, 'Joel and Ellie cross a ruined United States.', 'Action', 'the-last-of-us-ps3.webp', 8, 0),
    ('God of War III (PS3)', 12.99, 'Console Games', 0, 'Kratos climbs Mount Olympus to face Zeus.', 'Action', 'god-of-war-iii-ps3.webp', 8, 0),
    ('Uncharted 2: Among Thieves (PS3)', 12.99, 'Console Games', 0, 'Nathan Drake searches for Shambhala.', 'Action', 'uncharted-2-among-thieves-ps3.webp', 8, 0),
    ('Metal Gear Solid 4: Guns of the Patriots (PS3)', 14.99, 'Console Games', 0, 'An aging Snake''s last mission.', 'Action', 'metal-gear-solid-4-guns-of-the-patriots-ps3.webp', 8, 0),
    ('Bloodborne (PS4)', 19.99, 'Console Games', 0, 'Hunt beasts through the gothic city of Yharnam.', 'RPG', 'bloodborne-ps4.webp', 15, 0),
    ('Persona 5 Royal (PS4)', 29.99, 'Console Games', 0, 'The Phantom Thieves'' story with a new semester.', 'RPG', 'persona-5-royal-ps4.webp', 15, 0),
    ('Final Fantasy VII Remake (PS4)', 29.99, 'Console Games', 0, 'The Midgar chapter rebuilt from the ground up.', 'RPG', 'final-fantasy-vii-remake-ps4.webp', 15, 0),
    ('Kingdom Hearts III (PS4)', 19.99, 'Console Games', 0, 'Sora''s search for the seven guardians of light.', 'RPG', 'kingdom-hearts-iii-ps4.webp', 15, 0),
    ('Sonic Mania Plus (PS4)', 29.99, 'Console Games', 0, 'Classic 2D Sonic with Mighty and Ray.', 'Adventure', 'sonic-mania-plus-ps4.webp', 15, 0),
    ('God of War Ragnarök (PS5)', 69.99, 'Console Games', 0, 'Kratos and Atreus prepare for Ragnarök.', 'Action', 'god-of-war-ragnarok-ps5.webp', 25, 1),
    ('Final Fantasy VII Rebirth (PS5)', 69.99, 'Console Games', 0, 'Cloud and friends leave Midgar behind.', 'RPG', 'final-fantasy-vii-rebirth-ps5.webp', 25, 0),
    ('Final Fantasy XVI (PS5)', 49.99, 'Console Games', 0, 'Clive Rosfield''s story in the land of Valisthea.', 'RPG', 'final-fantasy-xvi-ps5.webp', 25, 0),
    ('Astro Bot (PS5)', 59.99, 'Console Games', 0, 'Rescue lost bots across dozens of planets.', 'Adventure', 'astro-bot-ps5.webp', 25, 0),
    ('Persona 3 Reload (PS5)', 69.99, 'Console Games', 0, 'A full remake of Persona 3.', 'RPG', 'persona-3-reload-ps5.webp', 25, 0),
    ('Halo: Combat Evolved (Xbox)', 19.99, 'Console Games', 0, 'Master Chief''s first landing on a Halo ring.', 'Shooter', 'halo-combat-evolved-xbox.webp', 5, 0),
    ('Halo 2 (Xbox)', 14.99, 'Console Games', 0, 'The sequel that brought Halo multiplayer online.', 'Shooter', 'halo-2-xbox.webp', 5, 0),
    ('Star Wars: Knights of the Old Republic (Xbox)', 19.99, 'Console Games', 0, 'An RPG set thousands of years before the films.', 'RPG', 'star-wars-knights-of-the-old-republic-xbox.webp', 5, 0),
    ('Fable (Xbox)', 19.99, 'Console Games', 0, 'Your choices shape your hero in Albion.', 'RPG', 'fable-xbox.webp', 5, 0),
    ('Jet Set Radio Future (Xbox)', 49.99, 'Console Games', 0, 'Skate and tag your way across a future Tokyo.', 'Action', 'jet-set-radio-future-xbox.webp', 5, 0),
    ('Halo 3 (Xbox 360)', 12.99, 'Console Games', 0, 'Master Chief finishes the fight.', 'Shooter', 'halo-3-xbox-360.webp', 8, 0),
    ('Halo: Reach (Xbox 360)', 14.99, 'Console Games', 0, 'Noble Team''s last stand on planet Reach.', 'Shooter', 'halo-reach-xbox-360.webp', 8, 0),
    ('Gears of War (Xbox 360)', 9.99, 'Console Games', 0, 'Marcus Fenix and Delta Squad face the Locust.', 'Shooter', 'gears-of-war-xbox-360.webp', 8, 0),
    ('Mass Effect 2 (Xbox 360)', 12.99, 'Console Games', 0, 'Commander Shepard recruits a team for a suicide mission.', 'RPG', 'mass-effect-2-xbox-360.webp', 8, 0),
    ('Lost Odyssey (Xbox 360)', 19.99, 'Console Games', 0, 'The story of Kaim, a man who has lived 1,000 years.', 'RPG', 'lost-odyssey-xbox-360.webp', 8, 0),
    ('Halo: The Master Chief Collection (Xbox One)', 19.99, 'Console Games', 0, 'Several Halo campaigns in one package.', 'Shooter', 'halo-the-master-chief-collection-xbox-one.webp', 12, 0),
    ('Rare Replay (Xbox One)', 19.99, 'Console Games', 0, 'Thirty games from the studio Rare.', 'Adventure', 'rare-replay-xbox-one.webp', 12, 0),
    ('Forza Horizon 4 (Xbox One)', 39.99, 'Console Games', 0, 'Open-world racing through Britain''s four seasons.', 'Racing', 'forza-horizon-4-xbox-one.webp', 12, 0),
    ('Sonic X Shadow Generations (Xbox Series X)', 49.99, 'Console Games', 0, 'Sonic Generations remastered with a new Shadow campaign.', 'Adventure', 'sonic-x-shadow-generations-xbox-series-x.webp', 20, 0),
    ('Forza Motorsport (Xbox Series X)', 69.99, 'Console Games', 0, 'Track racing with cars you build up over time.', 'Racing', 'forza-motorsport-xbox-series-x.webp', 20, 0);

-- Handheld Games (55)
INSERT INTO seed_products (name, price, category_name, category_id, description, subcategory, image_url, stock, featured) VALUES
    ('Pokémon Red (Game Boy)', 59.99, 'Handheld Games', 0, 'Where the journey through Kanto began.', 'RPG', 'pokemon-red-game-boy.webp', 4, 1),
    ('Pokémon Blue (Game Boy)', 59.99, 'Handheld Games', 0, 'Catch all 151 across the Kanto region.', 'RPG', 'pokemon-blue-game-boy.webp', 4, 0),
    ('Pokémon Yellow: Special Pikachu Edition (Game Boy)', 64.99, 'Handheld Games', 0, 'Explore Kanto with Pikachu walking behind you.', 'RPG', 'pokemon-yellow-special-pikachu-edition-game-boy.webp', 4, 0),
    ('Tetris (Game Boy)', 14.99, 'Handheld Games', 0, 'The puzzle game that came with the original Game Boy.', 'Puzzle', 'tetris-game-boy.webp', 4, 0),
    ('Super Mario Land 2: 6 Golden Coins (Game Boy)', 24.99, 'Handheld Games', 0, 'Mario takes his castle back from Wario.', 'Adventure', 'super-mario-land-2-6-golden-coins-game-boy.webp', 4, 0),
    ('Kirby''s Dream Land (Game Boy)', 24.99, 'Handheld Games', 0, 'Kirby''s very first game.', 'Adventure', 'kirbys-dream-land-game-boy.webp', 4, 0),
    ('Pokémon Gold (Game Boy Color)', 64.99, 'Handheld Games', 0, 'Explore Johto, then return to Kanto.', 'RPG', 'pokemon-gold-game-boy-color.webp', 4, 0),
    ('Pokémon Silver (Game Boy Color)', 64.99, 'Handheld Games', 0, 'Explore Johto, then return to Kanto.', 'RPG', 'pokemon-silver-game-boy-color.webp', 4, 0),
    ('Pokémon Crystal (Game Boy Color)', 149.99, 'Handheld Games', 0, 'The first Pokémon game that lets you play as a girl.', 'RPG', 'pokemon-crystal-game-boy-color.webp', 4, 0),
    ('Pokémon Trading Card Game (Game Boy Color)', 29.99, 'Handheld Games', 0, 'The card game in cartridge form.', 'Strategy', 'pokemon-trading-card-game-game-boy-color.webp', 4, 0),
    ('Pokémon Pinball (Game Boy Color)', 19.99, 'Handheld Games', 0, 'Catch Pokémon on the Red and Blue tables.', 'Puzzle', 'pokemon-pinball-game-boy-color.webp', 4, 0),
    ('The Legend of Zelda: Link''s Awakening DX (Game Boy Color)', 34.99, 'Handheld Games', 0, 'Link washes ashore on Koholint Island, in color.', 'Adventure', 'the-legend-of-zelda-links-awakening-dx-game-boy-color.webp', 4, 0),
    ('Pokémon Ruby (GBA)', 69.99, 'Handheld Games', 0, 'Explore Hoenn and stop Team Magma.', 'RPG', 'pokemon-ruby-gba.webp', 4, 0),
    ('Pokémon Sapphire (GBA)', 69.99, 'Handheld Games', 0, 'Explore Hoenn and stop Team Aqua.', 'RPG', 'pokemon-sapphire-gba.webp', 4, 0),
    ('Pokémon Emerald (GBA)', 149.99, 'Handheld Games', 0, 'The expanded Hoenn adventure, with the Battle Frontier.', 'RPG', 'pokemon-emerald-gba.webp', 4, 1),
    ('Pokémon FireRed (GBA)', 99.99, 'Handheld Games', 0, 'A remake of the original Kanto adventure.', 'RPG', 'pokemon-firered-gba.webp', 4, 0),
    ('Pokémon LeafGreen (GBA)', 89.99, 'Handheld Games', 0, 'A remake of the original Kanto adventure.', 'RPG', 'pokemon-leafgreen-gba.webp', 4, 0),
    ('Pokémon Mystery Dungeon: Red Rescue Team (GBA)', 34.99, 'Handheld Games', 0, 'You wake up as a Pokémon and join a rescue team.', 'RPG', 'pokemon-mystery-dungeon-red-rescue-team-gba.webp', 4, 0),
    ('Metroid Fusion (GBA)', 59.99, 'Handheld Games', 0, 'Samus is hunted by the SA-X aboard a research station.', 'Action', 'metroid-fusion-gba.webp', 4, 0),
    ('Metroid: Zero Mission (GBA)', 79.99, 'Handheld Games', 0, 'A remake of the original Metroid.', 'Action', 'metroid-zero-mission-gba.webp', 4, 0),
    ('The Legend of Zelda: The Minish Cap (GBA)', 74.99, 'Handheld Games', 0, 'Link shrinks to explore a tiny hidden world.', 'Adventure', 'the-legend-of-zelda-the-minish-cap-gba.webp', 4, 0),
    ('Final Fantasy VI Advance (GBA)', 69.99, 'Handheld Games', 0, 'Terra''s story with extra dungeons.', 'RPG', 'final-fantasy-vi-advance-gba.webp', 4, 0),
    ('Kingdom Hearts: Chain of Memories (GBA)', 24.99, 'Handheld Games', 0, 'Card-based battles inside Castle Oblivion.', 'RPG', 'kingdom-hearts-chain-of-memories-gba.webp', 4, 0),
    ('Sonic Advance (GBA)', 24.99, 'Handheld Games', 0, 'Side-scrolling Sonic with four playable characters.', 'Adventure', 'sonic-advance-gba.webp', 4, 0),
    ('Pokémon Diamond (DS)', 44.99, 'Handheld Games', 0, 'Explore Sinnoh and meet Dialga.', 'RPG', 'pokemon-diamond-ds.webp', 5, 0),
    ('Pokémon Pearl (DS)', 44.99, 'Handheld Games', 0, 'Explore Sinnoh and meet Palkia.', 'RPG', 'pokemon-pearl-ds.webp', 5, 0),
    ('Pokémon Platinum (DS)', 109.99, 'Handheld Games', 0, 'The expanded Sinnoh story, with Giratina.', 'RPG', 'pokemon-platinum-ds.webp', 5, 0),
    ('Pokémon HeartGold (DS)', 129.99, 'Handheld Games', 0, 'A remake of Gold, with your lead Pokémon following you.', 'RPG', 'pokemon-heartgold-ds.webp', 5, 1),
    ('Pokémon SoulSilver (DS)', 129.99, 'Handheld Games', 0, 'A remake of Silver, with your lead Pokémon following you.', 'RPG', 'pokemon-soulsilver-ds.webp', 5, 0),
    ('Pokémon Black (DS)', 64.99, 'Handheld Games', 0, 'A new cast of Pokémon in the Unova region.', 'RPG', 'pokemon-black-ds.webp', 5, 0),
    ('Pokémon White (DS)', 64.99, 'Handheld Games', 0, 'A new cast of Pokémon in the Unova region.', 'RPG', 'pokemon-white-ds.webp', 5, 0),
    ('Pokémon Black 2 (DS)', 129.99, 'Handheld Games', 0, 'Return to Unova two years later.', 'RPG', 'pokemon-black-2-ds.webp', 5, 0),
    ('Pokémon White 2 (DS)', 139.99, 'Handheld Games', 0, 'Return to Unova two years later.', 'RPG', 'pokemon-white-2-ds.webp', 5, 0),
    ('Pokémon Mystery Dungeon: Explorers of Sky (DS)', 69.99, 'Handheld Games', 0, 'Join Wigglytuff''s Guild and explore dungeons.', 'RPG', 'pokemon-mystery-dungeon-explorers-of-sky-ds.webp', 5, 0),
    ('New Super Mario Bros. (DS)', 24.99, 'Handheld Games', 0, 'A return to side-scrolling Mario.', 'Adventure', 'new-super-mario-bros-ds.webp', 5, 0),
    ('Mario Kart DS (DS)', 24.99, 'Handheld Games', 0, 'Portable kart racing with mission mode.', 'Racing', 'mario-kart-ds-ds.webp', 5, 0),
    ('Kingdom Hearts 358/2 Days (DS)', 24.99, 'Handheld Games', 0, 'Roxas''s time in Organization XIII.', 'RPG', 'kingdom-hearts-358-2-days-ds.webp', 5, 0),
    ('Pokémon X (3DS)', 34.99, 'Handheld Games', 0, 'Mega Evolution arrives in the Kalos region.', 'RPG', 'pokemon-x-3ds.webp', 6, 0),
    ('Pokémon Y (3DS)', 34.99, 'Handheld Games', 0, 'Mega Evolution arrives in the Kalos region.', 'RPG', 'pokemon-y-3ds.webp', 6, 0),
    ('Pokémon Omega Ruby (3DS)', 39.99, 'Handheld Games', 0, 'A remake of Ruby with Primal Groudon.', 'RPG', 'pokemon-omega-ruby-3ds.webp', 6, 0),
    ('Pokémon Alpha Sapphire (3DS)', 39.99, 'Handheld Games', 0, 'A remake of Sapphire with Primal Kyogre.', 'RPG', 'pokemon-alpha-sapphire-3ds.webp', 6, 0),
    ('Pokémon Sun (3DS)', 29.99, 'Handheld Games', 0, 'Take on the island challenge in Alola.', 'RPG', 'pokemon-sun-3ds.webp', 6, 0),
    ('Pokémon Moon (3DS)', 29.99, 'Handheld Games', 0, 'Take on the island challenge in Alola.', 'RPG', 'pokemon-moon-3ds.webp', 6, 0),
    ('Pokémon Ultra Sun (3DS)', 44.99, 'Handheld Games', 0, 'An alternate Alola story with Ultra Beasts.', 'RPG', 'pokemon-ultra-sun-3ds.webp', 6, 0),
    ('Pokémon Ultra Moon (3DS)', 44.99, 'Handheld Games', 0, 'An alternate Alola story with Ultra Beasts.', 'RPG', 'pokemon-ultra-moon-3ds.webp', 6, 0),
    ('The Legend of Zelda: Ocarina of Time 3D (3DS)', 24.99, 'Handheld Games', 0, 'The N64 classic rebuilt for 3DS.', 'Adventure', 'the-legend-of-zelda-ocarina-of-time-3d-3ds.webp', 6, 0),
    ('The Legend of Zelda: A Link Between Worlds (3DS)', 29.99, 'Handheld Games', 0, 'Link becomes a painting and walks along walls.', 'Adventure', 'the-legend-of-zelda-a-link-between-worlds-3ds.webp', 6, 0),
    ('Metroid: Samus Returns (3DS)', 39.99, 'Handheld Games', 0, 'A reimagining of Metroid II.', 'Action', 'metroid-samus-returns-3ds.webp', 6, 0),
    ('Persona Q: Shadow of the Labyrinth (3DS)', 34.99, 'Handheld Games', 0, 'The casts of Persona 3 and 4 share a dungeon.', 'RPG', 'persona-q-shadow-of-the-labyrinth-3ds.webp', 6, 0),
    ('Crisis Core: Final Fantasy VII (PSP)', 24.99, 'Handheld Games', 0, 'Zack Fair''s story before Final Fantasy VII.', 'RPG', 'crisis-core-final-fantasy-vii-psp.webp', 5, 0),
    ('God of War: Chains of Olympus (PSP)', 14.99, 'Handheld Games', 0, 'Kratos in the service of the gods.', 'Action', 'god-of-war-chains-of-olympus-psp.webp', 5, 0),
    ('Kingdom Hearts Birth by Sleep (PSP)', 29.99, 'Handheld Games', 0, 'Terra, Ventus and Aqua''s story.', 'RPG', 'kingdom-hearts-birth-by-sleep-psp.webp', 5, 0),
    ('Persona 3 Portable (PSP)', 29.99, 'Handheld Games', 0, 'Persona 3 with a second protagonist to choose.', 'RPG', 'persona-3-portable-psp.webp', 5, 0),
    ('Persona 4 Golden (PS Vita)', 39.99, 'Handheld Games', 0, 'The expanded edition of Persona 4.', 'RPG', 'persona-4-golden-ps-vita.webp', 4, 0),
    ('Gravity Rush (PS Vita)', 24.99, 'Handheld Games', 0, 'Kat falls in any direction through a floating city.', 'Action', 'gravity-rush-ps-vita.webp', 4, 0);

-- Consoles (16)
INSERT INTO seed_products (name, price, category_name, category_id, description, subcategory, image_url, stock, featured) VALUES
    ('Super Nintendo Entertainment System', 129.99, 'Consoles', 0, 'Nintendo''s 16-bit home console.', 'Nintendo', 'super-nintendo-entertainment-system.webp', 2, 0),
    ('Nintendo 64 Console', 99.99, 'Consoles', 0, 'Home console with four controller ports.', 'Nintendo', 'nintendo-64-console.webp', 2, 0),
    ('Nintendo GameCube Console (Indigo)', 109.99, 'Consoles', 0, 'The original purple GameCube.', 'Nintendo', 'nintendo-gamecube-console-indigo.webp', 2, 1),
    ('Nintendo Wii Console', 59.99, 'Consoles', 0, 'Motion-controlled home console.', 'Nintendo', 'nintendo-wii-console.webp', 2, 0),
    ('Nintendo Wii U Console 32GB', 139.99, 'Consoles', 0, 'Home console with the GamePad touchscreen.', 'Nintendo', 'nintendo-wii-u-console-32gb.webp', 2, 0),
    ('Nintendo Switch OLED Model', 349.99, 'Consoles', 0, 'Play on the TV or on its 7-inch OLED screen.', 'Nintendo', 'nintendo-switch-oled-model.webp', 2, 0),
    ('Nintendo Switch 2 Console', 449.99, 'Consoles', 0, 'The successor to Nintendo Switch.', 'Nintendo', 'nintendo-switch-2-console.webp', 2, 0),
    ('Sony PlayStation Console', 69.99, 'Consoles', 0, 'The original PlayStation.', 'PlayStation', 'sony-playstation-console.webp', 2, 0),
    ('Sony PlayStation 2 Slim Console', 109.99, 'Consoles', 0, 'The slim PS2, which also plays most PS1 games.', 'PlayStation', 'sony-playstation-2-slim-console.webp', 2, 0),
    ('Sony PlayStation 3 Slim Console', 119.99, 'Consoles', 0, 'HD home console with a Blu-ray drive.', 'PlayStation', 'sony-playstation-3-slim-console.webp', 2, 0),
    ('Sony PlayStation 4 Slim Console', 179.99, 'Consoles', 0, 'The slim model of the PS4.', 'PlayStation', 'sony-playstation-4-slim-console.webp', 2, 0),
    ('Sony PlayStation 5 Slim Console (Disc)', 549.99, 'Consoles', 0, 'The slim PS5 with a disc drive.', 'PlayStation', 'sony-playstation-5-slim-console-disc.webp', 2, 0),
    ('Microsoft Xbox Console', 89.99, 'Consoles', 0, 'The original Xbox.', 'Xbox', 'microsoft-xbox-console.webp', 2, 0),
    ('Microsoft Xbox 360 S Console', 89.99, 'Consoles', 0, 'The slim redesign of the Xbox 360.', 'Xbox', 'microsoft-xbox-360-s-console.webp', 2, 0),
    ('Microsoft Xbox One S Console', 149.99, 'Consoles', 0, 'The slim Xbox One.', 'Xbox', 'microsoft-xbox-one-s-console.webp', 2, 0),
    ('Microsoft Xbox Series X Console', 649.99, 'Consoles', 0, 'Microsoft''s 4K home console with a disc drive.', 'Xbox', 'microsoft-xbox-series-x-console.webp', 2, 0);

-- Handheld Consoles (9)
INSERT INTO seed_products (name, price, category_name, category_id, description, subcategory, image_url, stock, featured) VALUES
    ('Nintendo Game Boy (DMG-01)', 79.99, 'Handheld Consoles', 0, 'The original gray Game Boy.', 'Nintendo', 'nintendo-game-boy-dmg-01.webp', 3, 0),
    ('Game Boy Color (Atomic Purple)', 89.99, 'Handheld Consoles', 0, 'The see-through purple Game Boy Color.', 'Nintendo', 'game-boy-color-atomic-purple.webp', 3, 1),
    ('Game Boy Advance (Indigo)', 79.99, 'Handheld Consoles', 0, 'The original GBA in purple.', 'Nintendo', 'game-boy-advance-indigo.webp', 3, 0),
    ('Game Boy Advance SP', 109.99, 'Handheld Consoles', 0, 'The folding GBA with a lit screen.', 'Nintendo', 'game-boy-advance-sp.webp', 3, 0),
    ('Nintendo DS Lite', 69.99, 'Handheld Consoles', 0, 'Dual-screen handheld that also plays GBA games.', 'Nintendo', 'nintendo-ds-lite.webp', 3, 0),
    ('Nintendo 3DS XL', 199.99, 'Handheld Consoles', 0, 'Large-screen 3DS that also plays DS games.', 'Nintendo', 'nintendo-3ds-xl.webp', 3, 0),
    ('Nintendo Switch Lite', 199.99, 'Handheld Consoles', 0, 'Handheld-only Nintendo Switch.', 'Nintendo', 'nintendo-switch-lite.webp', 3, 0),
    ('Sony PSP-3000', 119.99, 'Handheld Consoles', 0, 'The third PSP model.', 'PlayStation', 'sony-psp-3000.webp', 3, 0),
    ('Sony PS Vita', 179.99, 'Handheld Consoles', 0, 'Handheld with two analog sticks and a touchscreen.', 'PlayStation', 'sony-ps-vita.webp', 3, 0);

-- Gaming Accessories (8)
INSERT INTO seed_products (name, price, category_name, category_id, description, subcategory, image_url, stock, featured) VALUES
    ('Super Nintendo Controller', 24.99, 'Gaming Accessories', 0, 'Original SNES controller.', 'Controller', 'super-nintendo-controller.webp', 8, 0),
    ('Nintendo 64 Controller', 29.99, 'Gaming Accessories', 0, 'Original three-handled N64 controller.', 'Controller', 'nintendo-64-controller.webp', 8, 0),
    ('Nintendo GameCube Controller', 44.99, 'Gaming Accessories', 0, 'Original wired GameCube controller.', 'Controller', 'nintendo-gamecube-controller.webp', 8, 0),
    ('Nintendo WaveBird Wireless Controller', 79.99, 'Gaming Accessories', 0, 'Wireless GameCube controller with receiver.', 'Controller', 'nintendo-wavebird-wireless-controller.webp', 8, 0),
    ('Sony DualShock 2 Controller', 24.99, 'Gaming Accessories', 0, 'Original PS2 controller.', 'Controller', 'sony-dualshock-2-controller.webp', 8, 0),
    ('Sony DualShock 4 Wireless Controller', 59.99, 'Gaming Accessories', 0, 'Wireless controller for PS4.', 'Controller', 'sony-dualshock-4-wireless-controller.webp', 8, 0),
    ('Xbox 360 Wireless Controller', 29.99, 'Gaming Accessories', 0, 'Wireless controller for Xbox 360.', 'Controller', 'xbox-360-wireless-controller.webp', 8, 0),
    ('Nintendo Switch Joy-Con Pair', 79.99, 'Gaming Accessories', 0, 'Left and right Joy-Con for Nintendo Switch.', 'Controller', 'nintendo-switch-joy-con-pair.webp', 8, 0);

-- Figurines & Collectibles (18)
INSERT INTO seed_products (name, price, category_name, category_id, description, subcategory, image_url, stock, featured) VALUES
    ('amiibo: Mario (Super Smash Bros.)', 15.99, 'Figurines & Collectibles', 0, 'Mario amiibo from the Super Smash Bros. series.', 'amiibo', 'amiibo-mario-super-smash-bros.webp', 6, 0),
    ('amiibo: Link (Super Smash Bros.)', 15.99, 'Figurines & Collectibles', 0, 'Link amiibo from the Super Smash Bros. series.', 'amiibo', 'amiibo-link-super-smash-bros.webp', 6, 0),
    ('amiibo: Samus (Super Smash Bros.)', 24.99, 'Figurines & Collectibles', 0, 'Samus amiibo from the Super Smash Bros. series.', 'amiibo', 'amiibo-samus-super-smash-bros.webp', 6, 0),
    ('amiibo: Pikachu (Super Smash Bros.)', 15.99, 'Figurines & Collectibles', 0, 'Pikachu amiibo from the Super Smash Bros. series.', 'amiibo', 'amiibo-pikachu-super-smash-bros.webp', 6, 1),
    ('amiibo: Charizard (Super Smash Bros.)', 24.99, 'Figurines & Collectibles', 0, 'Charizard amiibo from the Super Smash Bros. series.', 'amiibo', 'amiibo-charizard-super-smash-bros.webp', 6, 0),
    ('amiibo: Mewtwo (Super Smash Bros.)', 24.99, 'Figurines & Collectibles', 0, 'Mewtwo amiibo from the Super Smash Bros. series.', 'amiibo', 'amiibo-mewtwo-super-smash-bros.webp', 6, 0),
    ('amiibo: Sonic (Super Smash Bros.)', 19.99, 'Figurines & Collectibles', 0, 'Sonic amiibo from the Super Smash Bros. series.', 'amiibo', 'amiibo-sonic-super-smash-bros.webp', 6, 0),
    ('Takara Tomy Moncolle Pikachu Figure', 9.99, 'Figurines & Collectibles', 0, 'Small Pikachu figure from the Moncolle line.', 'Pokémon Figure', 'takara-tomy-moncolle-pikachu-figure.webp', 6, 0),
    ('Takara Tomy Moncolle Eevee Figure', 9.99, 'Figurines & Collectibles', 0, 'Small Eevee figure from the Moncolle line.', 'Pokémon Figure', 'takara-tomy-moncolle-eevee-figure.webp', 6, 0),
    ('Takara Tomy Moncolle Charizard Figure', 14.99, 'Figurines & Collectibles', 0, 'Charizard figure from the Moncolle line.', 'Pokémon Figure', 'takara-tomy-moncolle-charizard-figure.webp', 6, 0),
    ('Nendoroid Link: Breath of the Wild Ver.', 69.99, 'Figurines & Collectibles', 0, 'Good Smile Company figure with swappable parts.', 'Nendoroid', 'nendoroid-link-breath-of-the-wild-ver.webp', 6, 0),
    ('Nendoroid Kirby', 59.99, 'Figurines & Collectibles', 0, 'Good Smile Company figure with swappable parts.', 'Nendoroid', 'nendoroid-kirby.webp', 6, 0),
    ('Nendoroid Joker (Persona 5)', 64.99, 'Figurines & Collectibles', 0, 'Good Smile Company figure with swappable parts.', 'Nendoroid', 'nendoroid-joker-persona-5.webp', 6, 0),
    ('Funko Pop! Games: Pikachu', 12.99, 'Figurines & Collectibles', 0, 'Vinyl figure from the Pokémon line.', 'Funko Pop', 'funko-pop-games-pikachu.webp', 6, 0),
    ('Funko Pop! Games: Charizard', 12.99, 'Figurines & Collectibles', 0, 'Vinyl figure from the Pokémon line.', 'Funko Pop', 'funko-pop-games-charizard.webp', 6, 0),
    ('Funko Pop! Games: Mewtwo', 12.99, 'Figurines & Collectibles', 0, 'Vinyl figure from the Pokémon line.', 'Funko Pop', 'funko-pop-games-mewtwo.webp', 6, 0),
    ('Funko Pop! Games: Kratos', 14.99, 'Figurines & Collectibles', 0, 'Vinyl figure from the God of War line.', 'Funko Pop', 'funko-pop-games-kratos.webp', 6, 0),
    ('Funko Pop! Games: Sonic', 14.99, 'Figurines & Collectibles', 0, 'Vinyl figure from the Sonic the Hedgehog line.', 'Funko Pop', 'funko-pop-games-sonic.webp', 6, 0);

-- Trading Cards (6)
INSERT INTO seed_products (name, price, category_name, category_id, description, subcategory, image_url, stock, featured) VALUES
    ('Pokémon TCG: Scarlet & Violet Booster Pack', 4.99, 'Trading Cards', 0, 'Ten additional game cards from the Scarlet & Violet base set.', 'Booster Pack', 'pokemon-tcg-scarlet-and-violet-booster-pack.webp', 20, 0),
    ('Pokémon TCG: Scarlet & Violet-151 Booster Pack', 9.99, 'Trading Cards', 0, 'Cards featuring the original 151 Pokémon.', 'Booster Pack', 'pokemon-tcg-scarlet-and-violet-151-booster-pack.webp', 20, 1),
    ('Pokémon TCG: Surging Sparks Booster Pack', 4.99, 'Trading Cards', 0, 'From the Scarlet & Violet series, led by Pikachu ex.', 'Booster Pack', 'pokemon-tcg-surging-sparks-booster-pack.webp', 20, 0),
    ('Pokémon TCG: Prismatic Evolutions Elite Trainer Box', 69.99, 'Trading Cards', 0, 'Eevee-themed box with booster packs and accessories.', 'Elite Trainer Box', 'pokemon-tcg-prismatic-evolutions-elite-trainer-box.webp', 20, 0),
    ('Pokémon TCG: Crown Zenith Elite Trainer Box', 59.99, 'Trading Cards', 0, 'Booster packs and accessories from the Crown Zenith set.', 'Elite Trainer Box', 'pokemon-tcg-crown-zenith-elite-trainer-box.webp', 20, 0),
    ('Magic: The Gathering - Final Fantasy Play Booster', 6.99, 'Trading Cards', 0, 'Magic cards with characters from across Final Fantasy.', 'Booster Pack', 'magic-the-gathering-final-fantasy-play-booster.webp', 20, 0);

INSERT INTO products (name, price, category_id, description, subcategory, image_url, stock, featured)
SELECT s.name, s.price, c.category_id, s.description, s.subcategory, s.image_url, s.stock, s.featured
FROM seed_products s
JOIN categories c ON c.name = s.category_name
LEFT JOIN products p ON p.name = s.name AND p.category_id = c.category_id
WHERE p.product_id IS NULL
ORDER BY s.product_id;

-- If an earlier copy of this script was run, point its products at the new label files.
-- Only touches rows that still use the old placeholder file name.
UPDATE products p
JOIN seed_products s ON s.name = p.name
JOIN categories c ON c.category_id = p.category_id AND c.name = s.category_name
SET p.image_url = s.image_url
WHERE p.image_url = REPLACE(s.image_url, '.webp', '.jpg');

COMMIT;

DROP TEMPORARY TABLE seed_categories;
DROP TEMPORARY TABLE seed_products;

-- Result check
SELECT c.name AS category, COUNT(p.product_id) AS products
FROM categories c LEFT JOIN products p ON p.category_id = c.category_id
GROUP BY c.category_id, c.name ORDER BY c.category_id;
