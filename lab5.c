#include <stdio.h>
#include <stdlib.h>
#include <time.h>

#ifndef COMPILER_FLAG
#define COMPILER_FLAG "NONE"
#endif

volatile int sink_int;
volatile float sink_float;

// dane

void generate_data_int(int *a, int *b, int size) {
for (int i = 0; i < size; i++) {
        a[i] = (rand() % 1000) + 1;
    b[i] = (rand() % 1000) + 1;
    }
}

void generate_data_float(float *a, float *b,
                         int *src_a, int *src_b,
                   int size) {
for (int i = 0; i < size; i++) {
    a[i] = (float)src_a[i];
        b[i] = (float)src_b[i];
    }
}
// czas

double get_time_diff(struct timespec start,
                     struct timespec end) {
    return (end.tv_sec - start.tv_sec) +
(end.tv_nsec - start.tv_nsec) / 1e9;
}

// C
// int
void c_int_add(int *a, int *b, int *res, int sz) {
    for (int i = 0; i < sz; i++)
    res[i] = a[i] + b[i];
}
void c_int_sub(int *a, int *b, int *res, int sz) {
    for (int i = 0; i < sz; i++)
    res[i] = a[i] - b[i];
}

void c_int_mul(int *a, int *b, int *res, int sz) {
 for (int i = 0; i < sz; i++)
      res[i] = a[i] * b[i];
}
void c_int_div(int *a, int *b, int *res, int sz) {
    for (int i = 0; i < sz; i++)
res[i] = a[i] / b[i];
}

// float
void c_float_add(float *a, float *b, float *res, int sz) {
    for (int i = 0; i < sz; i++)
res[i] = a[i] + b[i];
}

void c_float_sub(float *a, float *b, float *res, int sz) {
    for (int i = 0; i < sz; i++)
    res[i] = a[i] - b[i];
}
void c_float_mul(float *a, float *b, float *res, int sz) {
for (int i = 0; i < sz; i++)
     res[i] = a[i] * b[i];
}

void c_float_div(float *a, float *b, float *res, int sz) {
    for (int i = 0; i < sz; i++)
    res[i] = a[i] / b[i];
}
// assembler
// int

void asm_int_add(int *a, int *b, int *res, int sz) {
for (int i = 0; i < sz; i++) {
        asm volatile(
            "movl %1, %0\n\t"
            "addl %2, %0"
            : "=r"(res[i])
            : "r"(a[i]), "r"(b[i])
        );
    }
}
void asm_int_sub(int *a, int *b, int *res, int sz) {
for (int i = 0; i < sz; i++) {
        asm volatile(
            "movl %1, %0\n\t"
            "subl %2, %0"
            : "=r"(res[i])
            : "r"(a[i]), "r"(b[i])
        );
    }
}
void asm_int_mul(int *a, int *b, int *res, int sz) {
    for (int i = 0; i < sz; i++) {
        asm volatile(
            "movl %1, %0\n\t"
            "imull %2, %0"
            : "=r"(res[i])
            : "r"(a[i]), "r"(b[i])
        );
    }
}

void asm_int_div(int *a, int *b, int *res, int sz) {
    for (int i = 0; i < sz; i++) {
        asm volatile(
            "movl %1, %%eax\n\t"
            "cltd\n\t"
            "idivl %2\n\t"
            "movl %%eax, %0"
            : "=r"(res[i])
            : "r"(a[i]), "r"(b[i])
            : "eax", "edx"
        );
    }
}

// float
void asm_float_add(float *a, float *b, float *res, int sz) {
    for (int i = 0; i < sz; i++) {
        asm volatile(
            "movss %1, %0\n\t"
            "addss %2, %0"
            : "=x"(res[i])
            : "x"(a[i]), "x"(b[i])
        );
    }
}
void asm_float_sub(float *a, float *b, float *res, int sz) {
    for (int i = 0; i < sz; i++) {
        asm volatile(
            "movss %1, %0\n\t"
            "subss %2, %0"
            : "=x"(res[i])
            : "x"(a[i]), "x"(b[i])
        );
    }
}
void asm_float_mul(float *a, float *b, float *res, int sz) {
    for (int i = 0; i < sz; i++) {
        asm volatile(
            "movss %1, %0\n\t"
            "mulss %2, %0"
            : "=x"(res[i])
            : "x"(a[i]), "x"(b[i])
        );
    }
}
void asm_float_div(float *a, float *b, float *res, int sz) {
    for (int i = 0; i < sz; i++) {
        asm volatile(
            "movss %1, %0\n\t"
            "divss %2, %0"
            : "=x"(res[i])
            : "x"(a[i]), "x"(b[i])
        );
    }
}
void measure_and_print(int size) {
    int *int_a = malloc(size * sizeof(int));
    int *int_b = malloc(size * sizeof(int));
    int *int_res = malloc(size * sizeof(int));
    float *float_a = malloc(size * sizeof(float));
    float *float_b = malloc(size * sizeof(float));
    float *float_res = malloc(size * sizeof(float));
    if (!int_a || !int_b || !int_res ||
        !float_a || !float_b || !float_res) {

        printf("Memory allocation failed\n");
        exit(1);
    }
    generate_data_int(int_a, int_b, size);
generate_data_float(
        float_a,
        float_b,
        int_a,
        int_b,
        size
    );
    struct timespec start, end;
    const int REPEAT = 100;

    // CSV
    printf(
        "repeat,size,flag,"
        "c_int_add,asm_int_add,"
        "c_int_sub,asm_int_sub,"
        "c_int_mul,asm_int_mul,"
        "c_int_div,asm_int_div,"
        "c_float_add,asm_float_add,"
        "c_float_sub,asm_float_sub,"
        "c_float_mul,asm_float_mul,"
        "c_float_div,asm_float_div\n"
    );
        for (int r = 0; r < REPEAT; r++) {

    double c_i_add, asm_i_add;
    double c_i_sub, asm_i_sub;
    double c_i_mul, asm_i_mul;       
double c_i_div, asm_i_div;
    double c_f_add, asm_f_add;
    double c_f_sub, asm_f_sub;
       double c_f_mul, asm_f_mul;
      double c_f_div, asm_f_div;

#define SINGLE_MEASURE(result, func, arr_a, arr_b, arr_res, sink) \
    clock_gettime(CLOCK_MONOTONIC, &start); \
    func(arr_a, arr_b, arr_res, size); \
    clock_gettime(CLOCK_MONOTONIC, &end); \
    sink = arr_res[size - 1]; \
    result = get_time_diff(start, end);
        // int

     SINGLE_MEASURE(
            c_i_add,
            c_int_add,
            int_a,
            int_b,
            int_res,
            sink_int
        );
SINGLE_MEASURE(
            asm_i_add,
            asm_int_add,
            int_a,
            int_b,
            int_res,
            sink_int
        );

    SINGLE_MEASURE(
            c_i_sub,
            c_int_sub,
            int_a,
            int_b,
            int_res,
            sink_int
        );

        SINGLE_MEASURE(
            asm_i_sub,
            asm_int_sub,
            int_a,
            int_b,
            int_res,
            sink_int
        );
    SINGLE_MEASURE(
            c_i_mul,
            c_int_mul,
            int_a,
            int_b,
            int_res,
            sink_int
        );

     SINGLE_MEASURE(
            asm_i_mul,
            asm_int_mul,
            int_a,
            int_b,
            int_res,
            sink_int
        );
        SINGLE_MEASURE(
            c_i_div,
            c_int_div,
            int_a,
            int_b,
            int_res,
            sink_int
        );

      SINGLE_MEASURE(
            asm_i_div,
            asm_int_div,
            int_a,
            int_b,
            int_res,
            sink_int
        );

        // float
        SINGLE_MEASURE(
            c_f_add,
            c_float_add,
            float_a,
            float_b,
            float_res,
            sink_float
        );
        SINGLE_MEASURE(
            asm_f_add,
            asm_float_add,
            float_a,
            float_b,
            float_res,
            sink_float
        );
        SINGLE_MEASURE(
            c_f_sub,
            c_float_sub,
            float_a,
            float_b,
            float_res,
            sink_float
        );
        SINGLE_MEASURE(
            asm_f_sub,
            asm_float_sub,
            float_a,
            float_b,
            float_res,
            sink_float
        );

        SINGLE_MEASURE(
            c_f_mul,
            c_float_mul,
            float_a,
            float_b,
            float_res,
            sink_float
        );

        SINGLE_MEASURE(
            asm_f_mul,
            asm_float_mul,
            float_a,
            float_b,
            float_res,
            sink_float
        );

        SINGLE_MEASURE(
            c_f_div,
            c_float_div,
            float_a,
            float_b,
            float_res,
            sink_float
        );

        SINGLE_MEASURE(
            asm_f_div,
            asm_float_div,
            float_a,
            float_b,
            float_res,
            sink_float
        );
        // zapis CSV
        printf(
            "%d,%d,%s,"
            "%.9f,%.9f,"
            "%.9f,%.9f,"
            "%.9f,%.9f,"
            "%.9f,%.9f,"
            "%.9f,%.9f,"
            "%.9f,%.9f,"
            "%.9f,%.9f,"
            "%.9f,%.9f\n",

            r + 1,
            size,
            COMPILER_FLAG,

            c_i_add,
            asm_i_add,

            c_i_sub,
            asm_i_sub,

            c_i_mul,
            asm_i_mul,

            c_i_div,
            asm_i_div,

            c_f_add,
            asm_f_add,

            c_f_sub,
            asm_f_sub,

            c_f_mul,
            asm_f_mul,

            c_f_div,
            asm_f_div
        );
    }
    free(int_a);
    free(int_b);
    free(int_res);
    free(float_a);
    free(float_b);
    free(float_res);
}

int main() {
    srand(time(NULL));
    int sizes[] = {
        100000,
        1000000,
        10000000
    };
    for (int i = 0; i < 3; i++) {
        measure_and_print(sizes[i]);
    }
    return 0;
}