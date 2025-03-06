import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Абстрактный класс для персонажей
abstract class Character {
    protected final String name;
    protected String state;
    protected Location location;
    protected ArrayList<Item> inventory = new ArrayList<Item>();

    public Character(String name, String state, Location location, ArrayList<Item> inventory) {
        this.name = name;
        this.state = state;
        this.location = location;
        this.inventory = inventory;
    }

    public void setState(String newState) {
        this.state = newState;
        System.out.println(name + " получил статус " + newState);
    }

    public void combineItems(ItemData item1, ItemData item2) {
        if (inventory.contains(item1.item()) && inventory.contains(item2.item())) {
            if (!item1.item().craft(item2) && !item2.item().craft(item1)){
                System.out.println("Эти предметы несовместимы");
            }
        } else {
            System.out.println("У " + name + " нету данных предметов");
        }
    }

    public int findItem(Item item){
        if (this.inventory.contains(item)){
            return this.inventory.indexOf(item);
        }
        System.out.println("У " + this.name + " нету предмета " + item);
        return -1;
    }

    public void think(String content){
        System.out.println(state + " " + name + " подумал:");
        System.out.println("\"" + content  + "\"");
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Character character = (Character) obj;
        return Objects.equals(name, character.name) && Objects.equals(state, character.state);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, state, location, inventory);
    }

    @Override
    public String toString() {
        return "Персонаж: " + name + ", состояние: " + state + ", место: " + location + ", инвентарь: " + inventory.toString();
    }
}

// Интерфейс для передвижения
interface Movable {
    void move(Location location);
}

// Класс Хромонога
class Hromonog extends Character implements Movable {
    public Hromonog(String name, String state, Location location, ArrayList<Item> inventory) {
        super(name, state, location, inventory);
    }

    public void webdown(Location location){
        System.out.println(state + " " + name + " спустился по паутинке к " + location);
        if(location.isFreedom() && !state.equals("Выбравшийся")){
            setState("Выбравшийся");
        }
    }

    @Override
    public void move(Location location) {
        System.out.println(state + " " + name + " переместился к месту " + location);
        this.location = location;
        if(location.isFreedom() && !state.equals("Выбравшийся")){
            setState("Выбравшийся");
        }
    }
}

// Класс Лимонишки (охранника)
class Lemonishka extends Character implements Movable{
    List<Character> notprisoners;

    public Lemonishka(String name, String state, Location location, ArrayList<Item> inventory, List<Character> notprisoners) {
        super(name, state, location, inventory);
        this.notprisoners = notprisoners;
    }

    public void checkCell() {
        System.out.println(state + " " + name + " заглянул в глазок");
        System.out.println(state + " " + name + " проверяет камеру:");
        boolean check = false;
        for(Character character:notprisoners){
            if (character.location.getDescription().equals("камера") || character.location.getDescription().equals("окно")){
                System.out.println(character.name + " попался");
                character.setState("Попавшийся");
                character.location = Location.CAMERA;
                System.out.println(character.name + " теперь сидит в камере :(");
                notprisoners.remove(character);
                check = true;
            } else {
                System.out.println(character.name + " не попался");
                character.setState("Ускользнувший");
            }
        }
        if(check){
            System.out.println("В камере всё плохо.");
        } else {
            System.out.println("В камере всё хорошо.");
        }
    }

    @Override
    public void move(Location location) {
        System.out.println(state + " " + name + " переместился к месту " + location);
        this.location = location;
    }
}

// Класс Чиполлино
class Chipollino extends Character implements Movable{
    public Chipollino(String name, String state, Location location, ArrayList<Item> inventory) {
        super(name, state, location, inventory);
    }

    @Override
    public void move(Location location) {
        System.out.println(state + " " + name + " не может переместиться к месту " + location + ", так как он заперт в камере!");
    }
}

enum Location {
    CAMERA("Камера"),
    WINDOW("Окно"),
    CORRIDOR("Коридор"),
    FREEDOM("Свобода"){
        @Override
        public boolean isFreedom(){
            return true;
        }
    },
    FURTHER_AFFAIRS("Дальше по своим делам"){
        @Override
        public boolean isFreedom(){
            return true;
        }
    };

    private final String description;

    Location(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public boolean isFreedom(){
        return false;
    }
}

enum Item {
    RUBASHKA("Рубашка") {
        @Override
        public void tear(ItemData owner) {
            KLOCHOK.transferTo(owner.owner());
        }
    },
    KLOCHOK("Клочок") {
        @Override
        public void split(ItemData owner) {
            POCHTOVAYA_BUMAGA.transferTo(owner.owner());
        }
    },
    POCHTOVAYA_BUMAGA("Почтовая бумага"),
    POHLEBKA("Похлебка") {
        @Override
        public boolean craft(ItemData item) {
            Item combined = KIRPICH, result = KRAZKA;
            if (item.item() == combined) {
                item.owner().inventory.remove(this);
                item.owner().inventory.remove(item.item());
                System.out.println(item.owner().name + " совместил " + this.getName() + " и " + item.item().getName());
                result.transferTo(item.owner());
                return true;
            }
            return false;
        }
    },
    LOZHKA("Ложка") {
        @Override
        public void scrape(ItemData item){
            System.out.println(item.owner().state + " " + item.owner().name + ", используя ложку наскреб со стены немного " + KIRPICH);
            KIRPICH.transferTo(item.owner());
        }

        @Override
        public boolean craft(ItemData item) {
            Item combined = KRAZKA, result = IMPROVIZIROVANNYY_KARANDASH;
            if (item.item() == combined) {
                item.owner().inventory.remove(this);
                item.owner().inventory.remove(item.item());
                System.out.println(item.owner().name + " совместил " + this.getName() + " и " + item.item().getName());
                result.transferTo(item.owner());
                return true;
            }
            return false;
        }
    },
    KIRPICH("Кирпич"),
    KRAZKA("Импровизированная краска"),
    IMPROVIZIROVANNYY_KARANDASH("Импровизированный карандаш") {
        @Override
        public boolean craft(ItemData item) {
            Item combined = POCHTOVAYA_BUMAGA, result = NABOR_PISEM;
            if (item.item() == combined) {
                item.owner().inventory.remove(this);
                item.owner().inventory.remove(item.item());
                System.out.println(item.owner().name + " совместил " + this.getName() + " и " + item.item().getName());
                result.transferTo(item.owner());
                return true;
            }
            return false;
        }
    },
    NABOR_PISEM("Набор писем"){
        @Override
        public void writeLetter(ItemData item, String recipient, String content) {
            System.out.println(item.owner().name + " написал письмо для " + recipient + " в котором говорилось:");
            System.out.println("\"" + content + "\"");
        }
    };

    private final String name;

    Item(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void scrape(ItemData item){};
    public void tear(ItemData owner){};
    public void split(ItemData owner){};
    public void writeLetter(ItemData item, String recipient, String content){};

    public boolean craft(ItemData item) {
        return false;
    }

    public void transferTo(ItemData item, Character newOwner) {
        System.out.println(item.owner().name + " передал " + newOwner.name + " " + this.name);
        item.owner().inventory.remove(this);
        newOwner.inventory.add(this);
    }

    public void transferTo(Character newOwner) {
        System.out.println(newOwner.name + " получил " + this.name);
        newOwner.inventory.add(this);
    }

}

// Запись для хранения информации о предмете
record ItemData(Item item, Character owner) { }


public class Main {
    public static void main(String[] args) {
        ArrayList<Item> inventory_hromonog = new ArrayList<Item>();
        ArrayList<Item> inventory_lemonishka = new ArrayList<Item>();
        ArrayList<Item> inventory_chipollino = new ArrayList<Item>();

        inventory_chipollino.add(Item.RUBASHKA);
        inventory_lemonishka.add(Item.POHLEBKA);
        inventory_lemonishka.add(Item.LOZHKA);

        Hromonog hromonog = new Hromonog("Хромоног", "Хромающий", Location.CAMERA, inventory_hromonog);
        ArrayList<Character> notprisoners = new ArrayList<Character>();
        notprisoners.add(hromonog);
        Lemonishka lemonishka = new Lemonishka("Лимонишка", "Надзирающий", Location.CAMERA, inventory_lemonishka, notprisoners);
        Chipollino chipollino = new Chipollino("Чиполлино", "", Location.CAMERA, inventory_chipollino);

        // Побег Хромонога
        hromonog.move(Location.WINDOW);
        hromonog.move(Location.CORRIDOR);
        lemonishka.checkCell();
        hromonog.webdown(Location.FREEDOM);
        hromonog.move(Location.FURTHER_AFFAIRS);

        // Действия Чиполлино
        if (chipollino.findItem(Item.RUBASHKA) != -1){
            chipollino.inventory.get(chipollino.findItem(Item.RUBASHKA)).tear(new ItemData(Item.RUBASHKA, chipollino));
        }

        if (chipollino.findItem(Item.KLOCHOK) != -1){
            chipollino.inventory.get(chipollino.findItem(Item.KLOCHOK)).split(new ItemData(Item.RUBASHKA, chipollino));
        }

        chipollino.setState("Удовлетворённый");

        chipollino.think("Вот и почтовая бумага. Теперь подождем, пока принесут чернила.");

        if (lemonishka.findItem(Item.POHLEBKA) != -1){
            lemonishka.inventory.get(lemonishka.findItem(Item.POHLEBKA)).transferTo((new ItemData(lemonishka.inventory.get(lemonishka.findItem(Item.POHLEBKA)), lemonishka)), chipollino);
        }

        if (lemonishka.findItem(Item.LOZHKA) != -1){
            lemonishka.inventory.get(lemonishka.findItem(Item.LOZHKA)).transferTo((new ItemData(lemonishka.inventory.get(lemonishka.findItem(Item.LOZHKA)), lemonishka)), chipollino);
        }

        if (chipollino.findItem(Item.LOZHKA) != -1){
            chipollino.inventory.get(chipollino.findItem(Item.LOZHKA)).scrape(new ItemData(Item.RUBASHKA, chipollino));
        }

        chipollino.combineItems(new ItemData(Item.KIRPICH, chipollino), new ItemData(Item.POHLEBKA, chipollino));
        chipollino.combineItems(new ItemData(Item.LOZHKA, chipollino), new ItemData(Item.KRAZKA, chipollino));
        chipollino.combineItems(new ItemData(Item.IMPROVIZIROVANNYY_KARANDASH, chipollino), new ItemData(Item.POCHTOVAYA_BUMAGA, chipollino));

        if (chipollino.findItem(Item.NABOR_PISEM) != -1){
            chipollino.inventory.get(chipollino.findItem(Item.NABOR_PISEM)).writeLetter(new ItemData(Item.NABOR_PISEM, chipollino), "Отец", "Дорогой отец! Ты помнишь, что я тебе обещал? Так вот, эта минута приближается. Я все хорошо обдумал. Целую тебя. Твой сын Чиполлино.");
            chipollino.inventory.get(chipollino.findItem(Item.NABOR_PISEM)).writeLetter(new ItemData(Item.NABOR_PISEM, chipollino), "Крот", "");
        }
    }
}
