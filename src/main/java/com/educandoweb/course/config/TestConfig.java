package com.educandoweb.course.config;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import com.educandoweb.course.entities.Brand;
import com.educandoweb.course.entities.Carrier;
import com.educandoweb.course.entities.Category;
import com.educandoweb.course.entities.Order;
import com.educandoweb.course.entities.OrderItem;
import com.educandoweb.course.entities.Payment;
import com.educandoweb.course.entities.Product;
import com.educandoweb.course.entities.Segment;
import com.educandoweb.course.entities.Shipment;
import com.educandoweb.course.entities.CorporateClient;
import com.educandoweb.course.entities.Expense;
import com.educandoweb.course.entities.IndividualClient;
import com.educandoweb.course.entities.enums.ExpenseCategory;
import com.educandoweb.course.entities.enums.OrderStatus;
import com.educandoweb.course.repositories.*;
import com.educandoweb.course.services.OrderService;

@Configuration
@Profile("test")
public class TestConfig implements CommandLineRunner{

	@Autowired
    private BrandRepository brandRepository;
	
	@Autowired
	private ClientRepository clientRepository;
	
	@Autowired
	private OrderRepository orderRepository;

	@Autowired
	private CategoryRepository categoryRepository;
	
	@Autowired
	private ProductRepository productRepository;
	
	@Autowired
	private OrderItemRepository orderItemRepository;
	
	@Autowired
	private ExpenseRepository expenseRepository;
	
	@Autowired
	private CarrierRepository carrierRepository;
	
	@Autowired
	private SegmentRepository segmentRepository;
	
	@Autowired
    private OrderService orderService;
	
	
    TestConfig(BrandRepository brandRepository) {
        this.brandRepository = brandRepository;
    } 
	
	@Override
	public void run(String... args) throws Exception {
		
		Category cat1 = new Category(null, "Electronics");
		Category cat2 = new Category(null, "Books");
		Category cat3 = new Category(null, "Computers");
		Category cat4 = new Category(null, "Gamer");
		
		Brand b1 = new Brand(null, "Microsoft");
		Brand b2 = new Brand(null, "Apple");
		Brand b3 = new Brand(null, "Pearson");
		Brand b4 = new Brand(null, "Saraiva");
		Brand b5 = new Brand(null, "O'Reilly");
		Brand b6 = new Brand(null, "TechBooks");
		Brand b7 = new Brand(null, "Samsung");
		Brand b8 = new Brand(null, "Packt Publishing");
		
		Carrier car1 = new Carrier(null, "Correios");
		Carrier car2 = new Carrier(null, "DHL");
		Carrier car3 = new Carrier(null, "UBER");
		Carrier car4 = new Carrier(null, "99Entregas");
		Carrier car5 = new Carrier(null, "Lalamove");
		
		categoryRepository.saveAll(Arrays.asList(cat1, cat2, cat3, cat4));
		brandRepository.saveAll(Arrays.asList(b1, b2, b3, b4, b5, b6, b7, b8));
		carrierRepository.saveAll(Arrays.asList(car1, car2, car3, car4, car5));
		
		Product p1 = new Product(null, "The Lord of the Rings", "Lorem ipsum dolor sit amet, consectetur.", 90.5, 80.0, "", "2093035968245");
		p1.setBrand(b3);
		Product p2 = new Product(null, "Smart TV", "Nulla eu imperdiet purus. Maecenas ante.", 2190.0, 2000.0, "", null);
		p2.setBrand(b7);
		Product p3 = new Product(null, "Macbook Pro", "Nam eleifend maximus tortor, at mollis.", 1250.0, 1000.0, "", null);
		p3.setBrand(b2);
		Product p4 = new Product(null, "PC Gamer", "Donec aliquet odio ac rhoncus cursus.", 1200.0, 1000.0, "", null);
		p4.setBrand(b7);
		Product p5 = new Product(null, "Rails for Dummies", "Cras fringilla convallis sem vel faucibus.", 100.99, 50.0, "", null);
		p5.setBrand(b8);
		Product p6 = new Product(null, "Age of Empires", "Game for PC.", 135.99, 130.0, "http://localhost:8080/uploads/products/4eecf924_Age_of_Empires_II.jpg", "5488194547672");
		p6.setBrand(b1);
		
		productRepository.saveAll(Arrays.asList(p1, p2, p3, p4, p5, p6));
		
				
		p1.getCategories().add(cat2);
		p2.getCategories().add(cat1);
		p2.getCategories().add(cat3);
		p3.getCategories().add(cat3);
		p4.getCategories().add(cat3);
		p5.getCategories().add(cat2);
		p6.getCategories().add(cat4);
		
				
		productRepository.saveAll(Arrays.asList(p1, p2, p3, p4, p5, p6));

		IndividualClient u1 = new IndividualClient(null, "", "", "", "", "", "", "", "", "", "USUARIO_FINAL");
		IndividualClient u2 = new IndividualClient(null, "Rua das Acácias", "200", "", "Rio de Janeiro", "RJ", "22041-001", "joao@gmail.com", "222222222", "98765432100", "João Silva");
		IndividualClient u3 = new IndividualClient(null, "Avenida Paulista", "300", "Conjunto 12", "São Paulo", "SP", "01310-100", "ana@gmail.com", "333333333", "11122233344", "Ana Souza");
		IndividualClient u4 = new IndividualClient(null, "Rua Goiás", "400", "", "Belo Horizonte", "MG", "30130-010", "carlos@gmail.com", "444444444", "22233344455", "Carlos Mendes");
		IndividualClient u5 = new IndividualClient(null, "Rua das Palmeiras", "500", "", "Curitiba", "PR", "80010-000", "fernanda@gmail.com", "555555555", "33344455566", "Fernanda Lima");
		IndividualClient u6 = new IndividualClient(null, "Avenida Beira Mar", "600", "", "Fortaleza", "CE", "60165-121", "bruno@gmail.com", "666666666", "44455566677", "Bruno Costa");
		IndividualClient u7 = new IndividualClient(null, "Rua XV de Novembro", "700", "Sala 10", "Curitiba", "PR", "80020-310", "juliana@gmail.com", "777777777", "55566677788", "Juliana Alves");
		IndividualClient u8 = new IndividualClient(null, "Avenida Atlântica", "800", "", "Rio de Janeiro", "RJ", "22021-001", "rafael@gmail.com", "888888888", "66677788899", "Rafael Martins");
		IndividualClient u9 = new IndividualClient(null, "Rua das Flores", "900", "", "Porto Alegre", "RS", "90020-001", "patricia@gmail.com", "999999999", "77788899900", "Patricia Rocha");
		IndividualClient u10 = new IndividualClient(null, "Avenida Afonso Pena", "1000", "", "Belo Horizonte", "MG", "30130-003", "lucas@gmail.com", "101010101", "88899900011", "Lucas Pereira");
		IndividualClient u11 = new IndividualClient(null, "Rua Sete de Setembro", "1100", "", "Salvador", "BA", "40060-001", "camila@gmail.com", "111111111", "99900011122", "Camila Fernandes");
		IndividualClient u12 = new IndividualClient(null, "Avenida Brasil", "1200", "", "Brasília", "DF", "70040-010", "marcos@gmail.com", "121212121", "00011122233", "Marcos Silva");
		
		CorporateClient c1 = new CorporateClient(null, "Business Ave", "500", "Suite 10", "Los Angeles", "CA", "90001", "contact@techcorp.com", "444444444", "11222333000199", "Tech Corp", "123456789", "LA");
		CorporateClient c2 = new CorporateClient(null, "Industrial Road", "800", "", "Houston", "TX", "77001", "finance@buildit.com", "555555555", "99888777000155", "BuildIt Ltd", "987654321", "HT");

		Shipment sh1 = new Shipment(null, car1, "ABCX19633", Instant.parse("2019-06-30T10:53:07Z"), "", "Atraso devido a greve dos correios");
		Shipment sh2 = new Shipment(null, car3, "SXCV-5526", Instant.parse("2019-09-30T10:53:07Z"), "", "");
		
		Segment se1 = new Segment(null, "Atelier", "#780481", true);
		Segment se2 = new Segment(null, "Higiene", "#0505bd", true);
		Segment se3 = new Segment(null, "Papelaria", "#6d6d03", false);
		
		segmentRepository.saveAll(Arrays.asList(se1, se2, se3));
		
		Order o1 = new Order(null, Instant.parse("2019-06-20T19:53:07Z"), OrderStatus.ABERTO, u1, se1);
		o1.setNumero(orderService.gerarNumeroPedido());

		Order o2 = new Order(null, Instant.parse("2019-07-21T03:42:10Z"), OrderStatus.FINALIZADO, u2, se2);
		o2.setNumero(orderService.gerarNumeroPedido());

		Order o3 = new Order(null, Instant.parse("2019-07-22T15:21:22Z"), OrderStatus.EM_PRODUCAO, u1, se1);
		o3.setNumero(orderService.gerarNumeroPedido());

		Order o4 = new Order(null, Instant.parse("2019-08-01T10:15:30Z"), OrderStatus.ABERTO, u3, se1);
		o4.setNumero(orderService.gerarNumeroPedido());

		Order o5 = new Order(null, Instant.parse("2026-08-03T14:22:11Z"), OrderStatus.FINALIZADO, u4, se1);
		o5.setNumero(orderService.gerarNumeroPedido());

		Order o6 = new Order(null, Instant.parse("2019-08-05T09:05:45Z"), OrderStatus.ENVIADO, u5, se1);
		o6.setNumero(orderService.gerarNumeroPedido());
		o6.setShipment(sh1);

		Order o7 = new Order(null, Instant.parse("2019-08-10T18:33:50Z"), OrderStatus.CANCELADO, u6, se1);
		o7.setNumero(orderService.gerarNumeroPedido());

		Order o8 = new Order(null, Instant.parse("2019-08-12T21:17:05Z"), OrderStatus.ABERTO, u7, se1);
		o8.setNumero(orderService.gerarNumeroPedido());

		Order o9 = new Order(null, Instant.parse("2019-08-15T07:44:19Z"), OrderStatus.EM_PRODUCAO, u8, se1);
		o9.setNumero(orderService.gerarNumeroPedido());

		Order o10 = new Order(null, Instant.parse("2018-08-18T16:29:37Z"), OrderStatus.ENVIADO, u9, se1);
		o10.setNumero(orderService.gerarNumeroPedido());
		o10.setShipment(sh2);

		Order o11 = new Order(null, Instant.parse("2018-08-20T11:11:11Z"), OrderStatus.FINALIZADO, u10, se1);
		o11.setNumero(orderService.gerarNumeroPedido());

		Order o12 = new Order(null, Instant.parse("2017-08-22T13:55:42Z"), OrderStatus.CANCELADO, u11, se1);
		o12.setNumero(orderService.gerarNumeroPedido());

		Order o13 = new Order(null, Instant.parse("2026-06-25T19:40:00Z"), OrderStatus.FINALIZADO, u12, se1);
		o13.setNumero(orderService.gerarNumeroPedido());

		
		clientRepository.saveAll(List.of(
			    u1, u2, u3, u4, u5, u6, u7, u8, u9, u10, u11, u12,
			    c1, c2
			));


		orderRepository.saveAll(Arrays.asList(
		        o1, o2, o3, o4, o5, o6,
		        o7, o8, o9, o10, o11, o12, o13
		));

		OrderItem oi1 = new OrderItem(o1, p1, 2, p1.getPrice());
		OrderItem oi2 = new OrderItem(o1, p3, 1, p3.getPrice());
		OrderItem oi3 = new OrderItem(o2, p3, 2, p3.getPrice());
		OrderItem oi4 = new OrderItem(o3, p5, 2, p5.getPrice());
		OrderItem oi5 = new OrderItem(o4, p2, 1, p2.getPrice());
		OrderItem oi6 = new OrderItem(o4, p4, 3, p4.getPrice());

		OrderItem oi7 = new OrderItem(o5, p1, 2, p1.getPrice());
		OrderItem oi8 = new OrderItem(o5, p5, 1, p5.getPrice());
		OrderItem oi9 = new OrderItem(o6, p3, 4, p3.getPrice());
		OrderItem oi10 = new OrderItem(o7, p2, 2, p2.getPrice());
		OrderItem oi11 = new OrderItem(o7, p4, 1, p4.getPrice());
		OrderItem oi12 = new OrderItem(o8, p5, 3, p5.getPrice());
		OrderItem oi13 = new OrderItem(o9, p1, 1, p1.getPrice());
		OrderItem oi14 = new OrderItem(o9, p3, 2, p3.getPrice());
		OrderItem oi15 = new OrderItem(o10, p4, 2, p4.getPrice());
		OrderItem oi16 = new OrderItem(o11, p2, 5, p2.getPrice());
		OrderItem oi17 = new OrderItem(o12, p5, 1, p5.getPrice());
		OrderItem oi18 = new OrderItem(o12, p1, 2, p1.getPrice());
		OrderItem oi19 = new OrderItem(o13, p3, 3, p3.getPrice());

		
		orderItemRepository.saveAll(Arrays.asList(
		        oi1, oi2, oi3, oi4,
		        oi5, oi6, oi7, oi8,
		        oi9, oi10, oi11, oi12,
		        oi13, oi14, oi15, oi16,
		        oi17, oi18, oi19
		));
	
		Payment pay1 = new Payment(null, Instant.parse("2019-06-20T21:53:07Z"), 181.00, "PIX", null, null, null, o1);
		o1.setPayment(pay1);
		
		Payment pay2 = new Payment(null, Instant.parse("2019-08-01T12:20:30Z"), 5790.00, "DINHEIRO", null, null, null, o4);
		o4.setPayment(pay2);

		Payment pay3 = new Payment(null, Instant.parse("2019-08-12T23:30:00Z"), 100.99, "PIX", null, null, null, o8);
		o8.setPayment(pay3);
		
		Payment pay4 = new Payment(null, Instant.parse("2019-09-29T23:30:00Z"), 2400.00, "PIX", null, null, null, o10);
		o10.setPayment(pay4);
		
		Payment pay5 = new Payment(null, Instant.parse("2019-09-29T23:30:00Z"), 5000.00, "PIX", null, null, null, o6);
		o6.setPayment(pay5);

		Payment pay6 = new Payment(null, Instant.parse("2026-06-29T23:30:00Z"), 5790.00, "PIX", null, null, null, o5);
		o5.setPayment(pay6);
		
		Payment pay7 = new Payment(null, Instant.parse("2020-09-29T23:30:00Z"), 10950.00, "PIX", null, null, null, o11);
		o11.setPayment(pay7);
		
		Payment pay8 = new Payment(null, Instant.parse("2022-09-29T23:30:00Z"), 2500.00, "PIX", null, null, null, o2);
		o2.setPayment(pay8);
		
		Payment pay9 = new Payment(null, Instant.parse("2022-09-29T23:30:00Z"), 3750.00, "PIX", null, null, null, o13);
		o13.setPayment(pay9);
		
		orderRepository.saveAll(Arrays.asList(o1, o4, o8, o10, o6, o5, o11, o2, o13));
		
		Expense exp1 = new Expense(null, Instant.parse("2026-05-04T12:30:00Z"), "Tecidos Sintéticos", 2400.99, ExpenseCategory.MATERIAL, "", se1);		
		Expense exp2 = new Expense(null, Instant.parse("2026-05-04T12:45:00Z"), "Impressora térmica Epson", 499.99, ExpenseCategory.MATERIAL, "", se2);	
		expenseRepository.saveAll(Arrays.asList(exp1, exp2));
		
	}
	
	
}
