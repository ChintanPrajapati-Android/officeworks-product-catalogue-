import nodemailer, { Transporter } from "nodemailer";
import { EmailDeliveryError } from "../../domain/error/DomainError";
import { EnquiryEmailPayload, EmailSenderPort } from "../../domain/port/EmailSenderPort";

export interface SmtpEmailConfig {
  readonly host: string;
  readonly port: number;
  readonly secure: boolean;
  readonly fromAddress: string;
  readonly salesInboxAddress: string;
}

export class SmtpEmailAdapter implements EmailSenderPort {
  private readonly transporter: Transporter;

  constructor(private readonly config: SmtpEmailConfig) {
    this.transporter = nodemailer.createTransport({
      host: config.host,
      port: config.port,
      secure: config.secure,
    });
  }

  async sendEnquiryEmail(payload: EnquiryEmailPayload): Promise<void> {
    const safeTitle = stripHeaderControlChars(payload.productTitle);
    const safeReplyTo = stripHeaderControlChars(payload.customerEmail);
    const subject = `[Product Enquiry] #${payload.productId} - ${safeTitle}`;
    const textBody = [
      `New Customer Product Enquiry`,
      `Enquiry ID: ${payload.enquiryId}`,
      `Submitted At: ${payload.submittedAt}`,
      ``,
      `Product: ${safeTitle} (ID: ${payload.productId}, Price: $${payload.productPrice.toFixed(2)})`,
      `Customer Name: ${payload.customerName}`,
      `Customer Email: ${safeReplyTo}`,
      `Customer Phone: ${payload.customerPhone ?? "Not provided"}`,
      ``,
      `Message:`,
      payload.message,
    ].join("\n");

    try {
      await this.transporter.sendMail({
        from: this.config.fromAddress,
        to: this.config.salesInboxAddress,
        replyTo: safeReplyTo,
        subject,
        text: textBody,
      });
    } catch (error) {
      throw new EmailDeliveryError("Unable to deliver enquiry email via SMTP.", error);
    }
  }
}

function stripHeaderControlChars(value: string): string {
  return value.replace(/[\r\n\0]+/g, " ").trim();
}
