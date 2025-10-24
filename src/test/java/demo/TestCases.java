package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;


// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;

public class TestCases {
    ChromeDriver driver;
    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

    /*
     * TODO: Write your tests here with testng @Test annotation. 
     * Follow `testCase01` `testCase02`... format or what is provided in instructions
     */

    @Test
    public void testCase01() throws InterruptedException{
        System.out.println("Start testcase_01");
        driver.get("https://www.flipkart.com/");
        

        //Creating object of wrappers.java class
        Wrappers wrapper = new Wrappers(driver); 

        //Search for product-Washing Machine
        
        Wrappers.sendKeys(driver, By.xpath("//input[@class='Pke_EE']"), "Washing Machine");
        System.out.println("Wait 1");
        Thread.sleep(3000);
        
        

        //Sort thr product list by popularity
        
        Wrappers.click(driver, By.xpath("//div[text()='Popularity']"));
        System.out.println("Wait 2");
        Thread.sleep(3000);
        

        //get the ratings for all the listed products
        List<WebElement> allRatings = wrapper.getElements(By.xpath("//div[contains(@class, '_75nlfW')]//div[contains(@class, 'XQDdHH')]"));
        
        //Get the count of products having raing <=4 star
        int count = 0;

        for(WebElement rating : allRatings){
            double value = Double.parseDouble(rating.getText());
            if(value <= 4.0){
                count++;
            }
        }
        System.out.println("Count of items having <= 4 star ratings is =" + count);
        System.out.println("End testcase_01");
    }
    

    @Test
    public void testCase02() throws InterruptedException {
        System.out.println("Start testcase_02");
        driver.get("https://www.flipkart.com/");
        Thread.sleep(3000);
        

        // Creating object of wrappers.java class
        Wrappers wrapper1 = new Wrappers(driver);

        //Search for product-iPhone
        Wrappers.sendKeys(driver, By.xpath("//input[@class='Pke_EE']"), "iPhone");
        System.out.println("Wait 3");
        Thread.sleep(3000);
        

        //get the list of products with the title and discount
        List<WebElement> titles = wrapper1.getElements(By.xpath("//div[@class='KzDlHZ']"));
        List<WebElement> discounts = wrapper1.getElements(By.xpath("//div[@class='UkUFwK']/span"));

        //print the items having discount >17%
        System.out.println("iPhones with more than 17% discount:\n");
        for (int i = 0; i < titles.size() && i < discounts.size(); i++) {
            String title = titles.get(i).getText();
            String discountText = discounts.get(i).getText().replaceAll("[^0-9]", ""); // remove non-digits

            if (!discountText.isEmpty()) {
                int discount = Integer.parseInt(discountText);

                if (discount > 17) {
                    System.out.println(title + " --> " + discount + "% off");
                }
            }
        }
        System.out.println("End TestCase_02");
    }


    @Test
    public void testCase03() throws InterruptedException {
        System.out.println("Start testcase_03");
        driver.get("https://www.flipkart.com/");
        Thread.sleep(3000);
        

        // Creating object of wrappers.java class
        Wrappers wrapper2 = new Wrappers(driver);

        //search for product
        Wrappers.sendKeys(driver, By.xpath("//input[@class='Pke_EE']"), "Coffee Mug");
        System.out.println("Wait 4");
        Thread.sleep(3000);

        //apply filter for item to have 4* and above
        Wrappers.click(driver, By.xpath("//div[contains(text(), '4') and contains(text(), 'above')]"));
        System.out.println("Wait 5");
        Thread.sleep(3000);
        
        //get all the product list
        List<WebElement> products = wrapper2.getElements(By.xpath("//div[@class='XQDdHH']"));

        //add title, review and img url to the arraylist
        List<Product> productList = new ArrayList<>();

        for (WebElement product : products) {
            String title = product.findElement(By.xpath("//a[@class='wjcEIp']")).getText();
            String reviewsText = product.findElement(By.xpath("//span[@class='Wphh3N']")).getText();
            String imgUrl = product.findElement(By.xpath("//img")).getAttribute("src");

            // Parse review number to fetch only the digits
            reviewsText = reviewsText.replaceAll("[^0-9]", "");
            int reviews = reviewsText.isEmpty() ? 0 : Integer.parseInt(reviewsText);

            productList.add(new Product(title, reviews, imgUrl));
        }

        productList.sort((a, b) -> Integer.compare(b.reviews, a.reviews));

        System.out.println("Top 5 Coffee Mugs with highest reviews:\n");
        for (int i = 0; i < Math.min(5, productList.size()); i++) {
            Product p = productList.get(i);
            System.out.println((i + 1) + ". " + p.title);
            System.out.println(" Image URL: " + p.imgUrl);
            System.out.println(" Reviews: " + p.reviews);

            System.out.println("Start testcase_03");
        }

    }

    static class Product {
        String title;
        int reviews;
        String imgUrl;

        Product(String title, int reviews, String imgUrl) {
            this.title = title;
            this.reviews = reviews;
            this.imgUrl = imgUrl;
        }
    }


    @BeforeTest
    public void startBrowser()
    {
        System.setProperty("java.util.logging.config.file", "logging.properties");

        // NOT NEEDED FOR SELENIUM MANAGER
        // WebDriverManager.chromedriver().timeout(30).setup();

        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();

        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);
        options.addArguments("--remote-allow-origins=*");

        System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log"); 

        driver = new ChromeDriver(options);

        driver.manage().window().maximize();
    }

    @AfterTest
    public void endTest()
    {
        driver.close();
        driver.quit();

    }
}