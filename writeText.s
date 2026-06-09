SYSEXIT = 1
EXIT_SUCCESS = 0
SYSREAD = 3
STDIN = 0
SYSWRITE = 4
STDOUT = 0
.data
buf: .ascii "     "
buf_len = . - buf

msg: .ascii "Write text (5):\n"

msg_len = . - msg

msg2: .ascii "written text: "
msg2_len = . - msg2

newline: .ascii "\n"
newline_len = . - newline

.text
.global _start

_start:
movl $SYSWRITE, %eax
movl $STDOUT, %ebx
movl $msg, %ecx
movl $msg_len, %edx
int $0x80

movl $SYSREAD, %eax
movl $STDIN, %ebx
movl $buf, %ecx
movl $buf_len, %edx
int $0x80

movl $SYSWRITE, %eax
movl $STDOUT, %ebx
movl $msg2, %ecx
movl $msg2_len, %edx
int $0x80

movl $SYSREAD, %eax
movl $STDIN, %ebx
movl $buf, %ecx
movl $buf_len, %edx
int $0x80

movl $SYSWRITE, %eax
movl $STDOUT, %ebx
movl $newline, %ecx
movl $newline_len, %edx
int $0x80


mov $SYSEXIT, %eax
mov $EXIT_SUCCESS, %ebx
int $0x80
