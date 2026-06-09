#include <stdio.h>
#include <stdlib.h>
#include <time.h>

#define SIZE 100000000 // 100 milionów elementów
	#define REPEATS 100     // 100 powtórzeń

// Funkcja obliczen



void calculatePressure_XMM(const float* h, float* p, float rho, float g, size_t size) {
float coeff = rho * g;
    
// Przygotowanie wektora 
    float v_coeff[4] = {coeff, coeff, coeff, coeff};
   
    
 for (size_t i = 0; i < size; i += 4) {
        __asm__ __volatile__ (
            "movups %1, %%xmm0\n\t"    
            "movups %2, %%xmm1\n\t"    
            "mulps %%xmm1, %%xmm0\n\t" // Mnozenie wektorowe
            "movups %%xmm0, %0\n\t"    // Zapisanie wynikow
            : "=m" (p[i])              
            : "m" (h[i]),              
              "m" (v_coeff[0])         
            : "xmm0", "xmm1", "memory" 
        );
    }
}

int main() 
{
    printf("Alokacja pamieci dla %d elementow...\n", SIZE);
   
    __attribute__((aligned(16))) static float h_arr[SIZE];
    __attribute__((aligned(16))) static float p_XMM[SIZE];

 float rho = 1000.0f;
  float g = 9.81f;
    for (size_t i = 0; i < SIZE; ++i) {
        h_arr[i] = 1.0f + (i % 200) * 0.25f;
    }

    printf("Rozpoczecie pomiarow czasu (100 powtorzen)...\n");
  double totalTimeXMM = 0.0;
   
    for (int k = 0; k < REPEATS; ++k) {
      struct timespec start, end;
        clock_gettime(CLOCK_MONOTONIC, &start);
        
        calculatePressure_XMM(h_arr, p_XMM, rho, g, SIZE);
        
        clock_gettime(CLOCK_MONOTONIC, &end);
     double time_ms = (end.tv_sec - start.tv_sec) * 1000.0 + (end.tv_nsec - start.tv_nsec) / 1000000.0;
        totalTimeXMM += time_ms;
    }

  double avgXMM = totalTimeXMM / REPEATS;
    printf("Sredni czas wykonania: %.2f ms\n\n", avgXMM);

// Zapis do pliku CSV
    printf("Zapisywanie wynikow do 'wyniki_lab61.csv'...\n");
    FILE *csv = fopen("wyniki_lab61.csv", "w");
  if (csv != NULL) {
        fprintf(csv, "METRYKA;Wartosc\n");
        fprintf(csv, "Metoda obliczen;XMM Wektorowy ASM (C)\n");
        fprintf(csv, "Sredni czas (ms);%.4f\n\n", avgXMM);
        
        fprintf(csv, "INDEKS;GLEBOKOSC h (m);CISNIENIE P (Pa)\n");
      for (size_t i = 0; i < 20; ++i) {
            fprintf(csv, "%zu;%.2f;%.2f\n", i, h_arr[i], p_XMM[i]);
        }
        fclose(csv);
        printf("Plik 'wyniki_lab61.csv' zyje.\n");
    } 
    
   else {
        fprintf(stderr, "Blad!\n");
    }

  return 0;
}




