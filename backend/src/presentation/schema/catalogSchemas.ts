import { z } from "zod";

export const ProductIdParamSchema = z.object({
  id: z.coerce.number().int().positive("Product ID must be a positive integer."),
});

export const CategoryParamSchema = z.object({
  category: z.string().trim().min(1, "Category must not be empty."),
});

export const SearchQuerySchema = z.object({
  q: z.string().trim().min(1, "Search term 'q' is required."),
});

export const SubmitEnquiryBodySchema = z.object({
  productId: z.coerce.number().int().positive("A valid productId is required."),
  customerName: z.string().trim().min(2, "Name must be at least 2 characters.").max(120),
  customerEmail: z.string().trim().email("Please enter a valid email address.").max(200),
  customerPhone: z
    .string()
    .trim()
    .max(30)
    .optional()
    .transform((value) => (value && value.length > 0 ? value : undefined)),
  message: z.string().trim().min(5, "Message must be at least 5 characters.").max(2000),
});
