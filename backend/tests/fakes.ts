import { Product } from "../src/domain/model/Product";
import { EmailSenderPort, EnquiryEmailPayload } from "../src/domain/port/EmailSenderPort";
import { ProductCatalogPort } from "../src/domain/port/ProductCatalogPort";

export const SAMPLE_PRODUCTS: readonly Product[] = [
  {
    id: 1,
    title: "Ergonomic Wireless Mouse",
    price: 49.99,
    description: "Compact wireless mouse with precision optical sensor",
    category: "electronics",
    imageUrl: "https://example.com/mouse.jpg",
    rating: { rate: 4.8, count: 210 },
  },
  {
    id: 2,
    title: "Mechanical Desk Keyboard",
    price: 129.0,
    description: "Tactile mechanical keyboard for daily office work",
    category: "electronics",
    imageUrl: "https://example.com/keyboard.jpg",
    rating: { rate: 4.7, count: 150 },
  },
  {
    id: 3,
    title: "USB-C Multiport Hub",
    price: 39.5,
    description: "7-in-1 adapter with HDMI and Ethernet",
    category: "electronics",
    imageUrl: "https://example.com/hub.jpg",
    rating: { rate: 4.1, count: 80 },
  },
  {
    id: 4,
    title: "Minimalist Gold Cuff",
    price: 185.0,
    description: "Brushed gold bracelet for everyday wear",
    category: "jewelery",
    imageUrl: "https://example.com/cuff.jpg",
    rating: { rate: 4.9, count: 95 },
  },
  {
    id: 5,
    title: "Canvas Laptop Backpack",
    price: 79.0,
    description: "Water-resistant commuter backpack with padded sleeve",
    category: "men's clothing",
    imageUrl: "https://example.com/backpack.jpg",
    rating: { rate: 4.6, count: 300 },
  },
  {
    id: 6,
    title: "Standing Desk Mat",
    price: 59.0,
    description: "Anti-fatigue cushioned mat for office standing desks",
    category: "home office",
    imageUrl: "https://example.com/mat.jpg",
    rating: { rate: 4.5, count: 120 },
  },
  {
    id: 7,
    title: "Desk Cable Tray",
    price: 25.0,
    description: "Under-desk steel cable organizer",
    category: "home office",
    imageUrl: "https://example.com/tray.jpg",
    rating: { rate: 3.9, count: 40 },
  },
];

export class InMemoryCatalogPort implements ProductCatalogPort {
  constructor(private readonly products: readonly Product[] = SAMPLE_PRODUCTS) {}

  async getAllProducts(): Promise<readonly Product[]> {
    return this.products;
  }

  async getProductById(id: number): Promise<Product | null> {
    return this.products.find((product) => product.id === id) ?? null;
  }

  async getCategories(): Promise<readonly string[]> {
    return [...new Set(this.products.map((product) => product.category))];
  }

  async getProductsByCategory(category: string): Promise<readonly Product[]> {
    return this.products.filter(
      (product) => product.category.toLowerCase() === category.toLowerCase(),
    );
  }
}

export class RecordingEmailSender implements EmailSenderPort {
  public readonly sentEmails: EnquiryEmailPayload[] = [];

  async sendEnquiryEmail(payload: EnquiryEmailPayload): Promise<void> {
    this.sentEmails.push(payload);
  }
}
