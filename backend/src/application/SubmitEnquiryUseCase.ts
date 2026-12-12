import crypto from "node:crypto";
import { ProductNotFoundError } from "../domain/error/DomainError";
import { EnquiryConfirmation, EnquiryInput } from "../domain/model/Enquiry";
import { EmailSenderPort } from "../domain/port/EmailSenderPort";
import { ProductCatalogPort } from "../domain/port/ProductCatalogPort";

export class SubmitEnquiryUseCase {
  constructor(
    private readonly catalogPort: ProductCatalogPort,
    private readonly emailSender: EmailSenderPort,
  ) {}

  async execute(input: EnquiryInput): Promise<EnquiryConfirmation> {
    const product = await this.catalogPort.getProductById(input.productId);
    if (!product) {
      throw new ProductNotFoundError(input.productId);
    }

    const enquiryId = crypto.randomUUID();
    const submittedAt = new Date().toISOString();

    await this.emailSender.sendEnquiryEmail({
      enquiryId,
      productId: product.id,
      productTitle: product.title,
      productPrice: product.price,
      customerName: input.customerName.trim(),
      customerEmail: input.customerEmail.trim(),
      customerPhone: input.customerPhone?.trim() || undefined,
      message: input.message.trim(),
      submittedAt,
    });

    return {
      enquiryId,
      productId: product.id,
      productTitle: product.title,
      message: "Thank you for your enquiry. Our sales team has received your message and will be in touch shortly.",
      submittedAt,
    };
  }
}
