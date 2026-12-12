export interface EnquiryInput {
  readonly productId: number;
  readonly customerName: string;
  readonly customerEmail: string;
  readonly customerPhone?: string;
  readonly message: string;
}

export interface EnquiryConfirmation {
  readonly enquiryId: string;
  readonly productId: number;
  readonly productTitle: string;
  readonly message: string;
  readonly submittedAt: string;
}
