export interface EnquiryEmailPayload {
  readonly enquiryId: string;
  readonly productId: number;
  readonly productTitle: string;
  readonly productPrice: number;
  readonly customerName: string;
  readonly customerEmail: string;
  readonly customerPhone?: string;
  readonly message: string;
  readonly submittedAt: string;
}

/**
 * Outbound port decoupling enquiry orchestration from the concrete email transport
 * (local Mailpit SMTP today, AWS SES in production).
 */
export interface EmailSenderPort {
  sendEnquiryEmail(payload: EnquiryEmailPayload): Promise<void>;
}
