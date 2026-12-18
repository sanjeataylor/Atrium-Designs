#include <stdio.h>

int main() {
    int choice;
    double total = 0.0;
    char again = 'y';

    printf("====================================\n");
    printf("       ATRIUM DESIGNS\n");
    printf("       Pricing Calculator\n");
    printf("====================================\n");

    while (again == 'y' || again == 'Y') {

        printf("\nAvailable Design Services:\n");
        printf("1. Logos             - $25\n");
        printf("2. Business Cards    - $25\n");
        printf("3. Flyers            - $50\n");
        printf("4. Banners           - $35\n");
        printf("5. Brochures         - $75\n");
        printf("6. Social Media Post - $40\n");
        printf("7. Marketing Videos  - $35\n");
        printf("0. Finish and show total\n");

        printf("\nEnter the number of a service: ");

        if (scanf("%d", &choice) != 1) {
            printf("Invalid input. Please enter a number.\n");
            return 1;
        }

        switch (choice) {
            case 1:
                total += 25.0;
                printf("Logo Design added.\n");
                break;

            case 2:
                total += 25.0;
                printf("Business Cards added.\n");
                break;

            case 3:
                total += 50.0;
                printf("Flyer Design added.\n");
                break;

            case 4:
                total += 35.0;
                printf("Banner Design added.\n");
                break;

            case 5:
                total += 75.0;
                printf("Brochure Design added.\n");
                break;

            case 6:
                total += 40.0;
                printf("Social Media Post added.\n");
                break;

            case 7:
                total += 35.0;
                printf("Marketing Video added.\n");
                break;

            case 0:
                again = 'n';
                continue;

            default:
                printf("Invalid choice. Please choose 0 through 7.\n");
                continue;
        }

        printf("Add another service? (y/n): ");
        scanf(" %c", &again);
    }

    printf("\n====================================\n");
    printf("Your estimated total: $%.2f\n", total);
    printf("Thank you for choosing Atrium Designs!\n");
    printf("====================================\n");

    return 0;
}
