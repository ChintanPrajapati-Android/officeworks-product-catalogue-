import { EnquiryEmailPayload, EmailSenderPort } from "../../domain/port/EmailSenderPort";

/**
 * Zero-dependency fallback email adapter for local runs without Docker/Mailpit.
 * Production AWS deployments would provide an AwsSesEmailAdapter implementing the same port.
 */
export class ConsoleEmailAdapter implements EmailSenderPort {
  constructor(private readonly salesInboxAddress: string) {}

  async sendEnquiryEmail(payload: EnquiryEmailPayload): Promise<void> {
    console.info(
      JSON.stringify({
        event: "ENQUIRY_EMAIL_DISPATCHED",
        to: this.salesInboxAddress,
        enquiryId: payload.enquiryId,
        productId: payload.productId,
        productTitle: payload.productTitle,
        customerEmail: payload.customerEmail,
        submittedAt: payload.submittedAt,
      }),
    );
  }
}
