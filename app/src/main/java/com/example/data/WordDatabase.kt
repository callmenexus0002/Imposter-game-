package com.example.data

data class CategoryInfo(
    val id: String,
    val name: String,
    val iconEmoji: String,
    val description: String,
    val words: List<String>
)

object WordDatabase {
    val categories: List<CategoryInfo> = listOf(
        CategoryInfo(
            id = "animal_nature",
            name = "Animal & Nature",
            iconEmoji = "🐾",
            description = "Wildlife, plants, landscapes & nature",
            words = listOf(
                "Lion", "Tiger", "Elephant", "Dolphin", "Eagle", "Forest", "Volcano", "River",
                "Desert", "Butterfly", "Penguin", "Kangaroo", "Giraffe", "Chameleon", "Gorilla",
                "Polar Bear", "Octopus", "Cheetah", "Peacock", "Cactus", "Waterfall", "Coral Reef",
                "Glacier", "Rainforest", "Koala", "Wolf", "Zebra", "Flamingo", "Whale", "Owl",
                "Sequoia", "Redwood", "Hummingbird", "Jellyfish", "Otter", "Panda", "Jaguar",
                "Platypus", "Hedgehog", "Geyser", "Canyon", "Savannah", "Tornado", "Avalanche"
            )
        ),
        CategoryInfo(
            id = "books",
            name = "Books",
            iconEmoji = "📚",
            description = "Literary works, classics & bestselling tales",
            words = listOf(
                "Harry Potter", "Sherlock Holmes", "The Hobbit", "The Alchemist", "1984",
                "To Kill a Mockingbird", "The Great Gatsby", "Pride and Prejudice", "Moby Dick",
                "The Catcher in the Rye", "Lord of the Rings", "The Chronicles of Narnia",
                "Frankenstein", "Dracula", "Don Quixote", "War and Peace", "Crime and Punishment",
                "The Odyssey", "Alice in Wonderland", "The Little Prince", "The Da Vinci Code",
                "Dune", "Fahrenheit 451", "Brave New World", "The Hunger Games", "Percy Jackson",
                "Treasure Island", "Robinson Crusoe", "Les Misérables", "The Shining", "Life of Pi",
                "The Kite Runner", "Jane Eyre", "Wuthering Heights", "Game of Thrones", "Animal Farm",
                "The Picture of Dorian Gray", "Catch-22", "Great Expectations", "A Christmas Carol"
            )
        ),
        CategoryInfo(
            id = "countries_cities",
            name = "Countries & Cities",
            iconEmoji = "🌍",
            description = "Global destinations, nations & capitals",
            words = listOf(
                "India", "Japan", "Paris", "London", "Tokyo", "New York", "Dubai", "Egypt",
                "Brazil", "Sydney", "Rome", "Canada", "Singapore", "Berlin", "Barcelona",
                "South Africa", "Bangkok", "Iceland", "San Francisco", "Amsterdam", "Rio de Janeiro",
                "Venice", "Seoul", "Norway", "Greece", "Mexico", "Istanbul", "Los Angeles",
                "Switzerland", "Hong Kong", "Cairo", "Moscow", "Argentina", "Hawaii", "Kyoto",
                "Morocco", "Vienna", "Prague", "Dublin", "New Zealand", "Kenya", "Portugal"
            )
        ),
        CategoryInfo(
            id = "famous_people",
            name = "Famous People",
            iconEmoji = "⭐",
            description = "Icons of history, science, sports & arts",
            words = listOf(
                "Albert Einstein", "Cristiano Ronaldo", "A. R. Rahman", "Leonardo da Vinci",
                "Lionel Messi", "Taylor Swift", "Steve Jobs", "Michael Jackson", "William Shakespeare",
                "Marie Curie", "Nelson Mandela", "Elon Musk", "Usain Bolt", "Frida Kahlo",
                "Wolfgang Mozart", "Beyonce", "Stephen Hawking", "Muhammad Ali", "Serena Williams",
                "Keanu Reeves", "Pablo Picasso", "Vincent van Gogh", "Isaac Newton", "Neil Armstrong",
                "Barack Obama", "Mahatma Gandhi", "Freddie Mercury", "Oprah Winfrey", "Walt Disney",
                "Charlie Chaplin", "Bruce Lee", "Michael Jordan", "Ludwig van Beethoven", "Tom Cruise",
                "Audrey Hepburn", "Marilyn Monroe", "Roger Federer", "Charles Darwin", "Bill Gates"
            )
        ),
        CategoryInfo(
            id = "games_leisure",
            name = "Games & Leisure",
            iconEmoji = "🎲",
            description = "Board games, outdoor activities & pastimes",
            words = listOf(
                "Chess", "Football", "Monopoly", "Hide and Seek", "Cricket", "Scrabble",
                "Poker", "Jenga", "Bowling", "Billiards", "Video Games", "Sudoku",
                "Camping", "Fishing", "Hiking", "Karaoke", "Roller Coaster", "Crossword",
                "Lego", "Dartboard", "Origami", "Picnic", "Laser Tag", "Paintball",
                "Escape Room", "Frisbee", "Kite Flying", "Rock Climbing", "Skateboarding",
                "Puzzle", "Trivia", "Ping Pong", "Badminton", "Uno", "Dominoes",
                "Musical Chairs", "Twister", "Treasure Hunt", "Card Trick", "Board Game"
            )
        ),
        CategoryInfo(
            id = "household",
            name = "Household",
            iconEmoji = "🛋️",
            description = "Everyday home items, furniture & appliances",
            words = listOf(
                "Refrigerator", "Sofa", "Television", "Mirror", "Fan", "Washing Machine",
                "Microwave", "Toaster", "Wardrobe", "Coffee Table", "Lamp", "Clock",
                "Blender", "Vacuum Cleaner", "Bookshelf", "Air Conditioner", "Dishwasher",
                "Dining Table", "Armchair", "Mattress", "Pillow", "Curtains", "Chandelier",
                "Ironing Board", "Kettle", "Broom", "Trash Can", "Shoe Rack", "Doorbell",
                "Toothbrush", "Hair Dryer", "Blanket", "Rug", "Stove", "Shower",
                "Bathtub", "Towel", "Hanger", "Nightstand", "Thermostat", "Chimney"
            )
        ),
        CategoryInfo(
            id = "movies_tv",
            name = "Movies & TV",
            iconEmoji = "🎬",
            description = "Blockbusters, cinematic classics & popular shows",
            words = listOf(
                "Avatar", "Titanic", "Stranger Things", "Friends", "Inception",
                "The Matrix", "Breaking Bad", "The Godfather", "Interstellar", "Star Wars",
                "Jurassic Park", "Avengers", "The Lion King", "Pulp Fiction", "The Office",
                "Gladiator", "Spiderman", "Batman", "Game of Thrones", "Squid Game",
                "Back to the Future", "The Dark Knight", "Forrest Gump", "Finding Nemo",
                "Toy Story", "Shrek", "Pirates of the Caribbean", "The Simpsons", "Sherlock",
                "Doctor Who", "Stranger Things", "Peaky Blinders", "Better Call Saul",
                "The Mandalorian", "Top Gun", "Oppenheimer", "Barbie", "La La Land"
            )
        ),
        CategoryInfo(
            id = "music",
            name = "Music",
            iconEmoji = "🎵",
            description = "Instruments, genres, live shows & musical terms",
            words = listOf(
                "Guitar", "Piano", "Violin", "Drums", "Concert", "Microphone",
                "Headphones", "Saxophone", "Trumpet", "Flute", "Bass", "Synthesizer",
                "Orchestra", "Choir", "Amplifier", "Turntable", "Opera", "Rock and Roll",
                "Jazz", "Hip Hop", "Classical", "Reggae", "Melody", "Acoustic",
                "Soundtrack", "Cello", "Harp", "Harmonica", "Tambourine", "Ukulele",
                "Record Player", "Vinyl", "Sheet Music", "Album", "Festival", "Rhythm",
                "Duet", "Solo", "Remix", "Beatbox", "Echo", "Metronome"
            )
        ),
        CategoryInfo(
            id = "professions",
            name = "Professions",
            iconEmoji = "💼",
            description = "Careers, occupations & daily callings",
            words = listOf(
                "Doctor", "Engineer", "Teacher", "Pilot", "Chef", "Architect",
                "Astronaut", "Firefighter", "Police Officer", "Detective", "Scientist",
                "Journalist", "Lawyer", "Photographer", "Surgeon", "Veterinarian",
                "Dentist", "Plumber", "Electrician", "Mechanic", "Carpenter", "Baker",
                "Nurse", "Flight Attendant", "Paramedic", "Judge", "Author", "Musician",
                "Actor", "Director", "Graphic Designer", "Librarian", "Farmer", "Sailor",
                "Archaeologist", "Diver", "Florist", "Barista", "Paramedic", "Soldier"
            )
        ),
        CategoryInfo(
            id = "sports",
            name = "Sports",
            iconEmoji = "⚽",
            description = "Athletic competitions, Olympic events & games",
            words = listOf(
                "Cricket", "Football", "Tennis", "Basketball", "Swimming", "Boxing",
                "Baseball", "Volleyball", "Rugby", "Golf", "Badminton", "Table Tennis",
                "Archery", "Gymnastics", "Wrestling", "Surfing", "Snowboarding", "Skiing",
                "Athletics", "Marathon", "Cycling", "Ice Hockey", "Formula 1", "Karate",
                "Judo", "Rowing", "Sailing", "Fencing", "Skateboarding", "Diving",
                "Polo", "Handball", "Water Polo", "Weightlifting", "Triathlon", "Bowling",
                "Bobsleigh", "Speed Skating", "Curling", "Equestrian"
            )
        ),
        CategoryInfo(
            id = "technology",
            name = "Technology",
            iconEmoji = "💻",
            description = "Gadgets, digital innovations, internet & computing",
            words = listOf(
                "Laptop", "Smartphone", "Robot", "Artificial Intelligence", "Keyboard",
                "Drone", "Tablet", "Smartwatch", "Virtual Reality", "Supercomputer",
                "Satellite", "3D Printer", "Bluetooth", "Internet", "Wi-Fi", "Microchip",
                "Server", "Algorithm", "Cloud Computing", "Fiber Optics", "Camera Sensor",
                "Monitor", "Headset", "Mouse", "Power Bank", "Processor", "Solid State Drive",
                "Graphics Card", "Antenna", "Laser", "Semiconductor", "Battery",
                "Solar Panel", "Smart Speaker", "Cryptocurrency", "Radar", "Nanotechnology",
                "Operating System", "Quantum Computer", "Smart Glasses"
            )
        ),
        CategoryInfo(
            id = "vehicles",
            name = "Vehicles",
            iconEmoji = "🚗",
            description = "Land, air, sea & space transportation",
            words = listOf(
                "Car", "Bus", "Train", "Bicycle", "Motorcycle", "Airplane",
                "Helicopter", "Boat", "Truck", "Metro", "Submarine", "Rocket",
                "Scooter", "Yacht", "Hovercraft", "Hot Air Balloon", "Ambulance",
                "Fire Engine", "Tractor", "Cruise Ship", "Tram", "Glider", "Canoe",
                "Kayak", "Ferry", "Bulldozer", "Monster Truck", "Space Shuttle",
                "Cable Car", "Rickshaw", "Skateboard", "Segway", "Cargo Ship",
                "Speedboat", "Zeppelin", "Monorail", "Golf Cart", "Snowmobile",
                "Forklift", "Campervan"
            )
        ),
        CategoryInfo(
            id = "food",
            name = "Food & Dining",
            iconEmoji = "🍔",
            description = "Delicious cuisine, snacks, desserts & beverages",
            words = listOf(
                "Pizza", "Burger", "Sushi", "Tacos", "Pasta", "Croissant", "Chocolate",
                "Ice Cream", "Pancake", "Steak", "Ramen", "Dumplings", "Hot Dog",
                "Cheesecake", "Waffles", "Sandwich", "Burrito", "Donut", "Bacon",
                "Nachos", "Curry", "Biryani", "French Fries", "Popcorn", "Smoothie",
                "Apple Pie", "Barbecue", "Cupcake", "Lasagna", "Avocado Toast",
                "Coffee", "Milkshake", "Lobster", "Spring Roll", "Omelette", "Brownie"
            )
        ),
        CategoryInfo(
            id = "science",
            name = "Science",
            iconEmoji = "🧪",
            description = "Physics, chemistry, biology & inventions",
            words = listOf(
                "Atom", "Microscope", "Gravity", "DNA", "Telescope", "Electricity",
                "Magnet", "Molecule", "Photosynthesis", "Black Hole", "Evolution",
                "Periodic Table", "Laboratory", "Laser", "Bacteria", "Virus",
                "Genetics", "Echo", "Spectrum", "Thermodynamics", "Radiation",
                "Fossil", "Supernova", "Velocity", "Neutron", "Electron", "Chromosome",
                "Vaccine", "Chemical Reaction", "Particle Collider", "Prism", "Volcano",
                "Quantum", "Kinetic Energy", "Optics", "Combustion", "Plasma"
            )
        ),
        CategoryInfo(
            id = "space",
            name = "Space & Cosmos",
            iconEmoji = "🚀",
            description = "Planets, stars, galaxies & cosmic voyages",
            words = listOf(
                "Astronaut", "Mars", "Moon", "Saturn", "Jupiter", "Milky Way",
                "Comet", "Asteroid", "Space Station", "Solar Eclipse", "Nebula",
                "Meteor", "Hubble Telescope", "Supernova", "Constellation", "Apollo",
                "Orbit", "Light Year", "Pluto", "Spaceship", "Cosmic Dust",
                "Voyager", "Interstellar", "Lunar Rover", "Space Suit", "Cosmonaut",
                "Exoplanet", "Galaxy", "Wormhole", "Gravity Well", "Deep Space",
                "Event Horizon", "Solar Flare", "Pulsar", "Quasar", "Andromeda"
            )
        )
    )

    fun getCategoryById(id: String): CategoryInfo? {
        return categories.firstOrNull { it.id == id }
    }
}
