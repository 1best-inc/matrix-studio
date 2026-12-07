grammar Mdl;

// 语法规则
domainModel
    : namespaceDeclaration? 
      (archetypeDeclaration boundedContextDeclaration* | boundedContextDeclaration+ archetypeDeclaration?)?
      contextMapDeclaration?
    ;

contextMapDeclaration
    : CONTEXTMAP LBRACE
      (contextNameDeclaration | contextRelation)+
    RBRACE
    ;

contextNameDeclaration
    : ID (STRING)?
    ;

contextRelation
    : ID ARROW ID relationshipType? (STRING)?
    ;

relationshipType
    : ID
    ;

// 添加词法规则
CONTEXTMAP: 'contextmap';

archetypeDeclaration
    : ARCHETYPE ID (STRING)? LBRACE
        configDeclaration*
        (layerDeclaration | assetDeclaration | templateDeclaration | actionDeclaration)*
    RBRACE
    ;

layerDeclaration
    : LAYER ID (STRING)? LBRACE
        configDeclaration*
    RBRACE
    ;

assetDeclaration
    : ASSET ID (STRING)? LBRACE
        configDeclaration*
    RBRACE
    ;

actionDeclaration
    : ACTION ID (STRING)? LBRACE
        configDeclaration*
    RBRACE
    ;

configDeclaration
    : ID COLON (STRING | INTEGER | arrayValue)
    ;

arrayValue
    : LBRACKET ((STRING | INTEGER) (COMMA (STRING | INTEGER))*)? RBRACKET
    ;

templateDeclaration
    : TEMPLATE ID (STRING)? MULTILINE_STRING
    ;

namespaceDeclaration
    : NAMESPACE STRING
    ;

boundedContextDeclaration
    : annotations CONTEXT ID (STRING)? LBRACE
      configDeclaration*
      (classDeclaration)*
    RBRACE
    ;

classDeclaration
    : annotations CLASS ID (STRING)? LBRACE 
        (fieldDeclaration | methodDeclaration | dependencyDeclaration | 
         eventHandlerDeclaration | taskDeclaration)*
        stateDeclaration?
      RBRACE
    | annotations INTERFACE ID (STRING)? LBRACE 
        methodDeclaration*
      RBRACE
    | annotations ENUM ID (STRING)? LBRACE 
        stateItem+
      RBRACE
    ;

annotations
    : annotation*
    ;    

stateDeclaration
    : STATES ID LBRACE stateItem+ RBRACE
      (TRANSITIONS LBRACE transitionItem+ RBRACE)?
    ;

stateItem
    : ID stateValue? (STRING)? (INITIAL)?
    ;

stateValue
    : LPAREN (INTEGER | STRING) RPAREN
    ;

transitionItem
    : fromState ARROW toState (STRING)?
      (PUBLISH eventName)?
    ;

fromState : ID;
toState : ID;
eventName : entityName;

annotation
    : AT ID (LPAREN (STRING | entityName) RPAREN)?
    ;

taskDeclaration
    : SCHEDULED LPAREN STRING RPAREN ID LPAREN RPAREN  LBRACE
         methodImplementation?
    RBRACE
    ;

eventHandlerDeclaration
    : (ON | SUBSCRIBE) entityName LBRACE
      methodImplementation?
    RBRACE
    ;

basicType    
    : STRING_TYPE | INTEGER_TYPE | LONG_TYPE | BIGDECIMAL 
    | FLOAT_TYPE | DOUBLE_TYPE | BOOLEAN_TYPE | DATE_TYPE 
    | DATETIME_TYPE
    ;

complexType
    : entityName;

entityName
    : ID;

nonCollType
    : basicType | complexType;

collectionType
    : listType | setType | mapType;

listType
    : LIST_TYPE LANGLE (basicType | complexType) RANGLE;

setType
    : SET_TYPE LANGLE (basicType | complexType) RANGLE;

mapType
    : MAP_TYPE LANGLE (basicType | complexType) COMMA
      (basicType | complexType) RANGLE;

validation   
    : REQUIRED
    | UNIQUE
    | MINLENGTH LPAREN INTEGER RPAREN
    | MAXLENGTH LPAREN INTEGER RPAREN
    | PATTERN LPAREN STRING RPAREN
    | MIN LPAREN INTEGER RPAREN
    | MAX LPAREN INTEGER RPAREN;

methodDeclaration
    : annotations ID LPAREN paramList? RPAREN (COLON returnType)? (STRING)? (LBRACE
        methodImplementation?
      RBRACE)?
    ;

methodImplementation
    : (HASH_ANNO | HASH_BODY) LBRACE
        (template | specList)
      RBRACE
    ;

template
    : MULTILINE_STRING
    ;

specList
    : specItem+
    ;

specItem
    : INTEGER DOT TEXT
    ;

fieldDeclaration
    : annotations ID COLON fieldType validation* (STRING)?
    ;

fieldType
    : basicType 
    | complexType 
    | collectionType
    | genericType
    ;

// 添加泛型类型支持
genericType
    : entityName LANGLE (fieldType) (COMMA fieldType)* RANGLE
    ;

paramList    
    : param (COMMA param)*;

param        
    : ID COLON fieldType;

returnType   
    : fieldType;

dependencyDeclaration
    : DEPENDS ON entityName (COMMA entityName)*
    ;

// 词法规则
fragment LETTER : [a-zA-Z];
fragment DIGIT  : [0-9];

// 调整顺序：MULTILINE_STRING 在前
MULTILINE_STRING: '"""' .*? '"""';
STRING: '"' ( '\\"' | ~["\r\n] )*? '"';

// 关键字优先定义
AT: '@';
HASH_ANNO: '#anno';
HASH_BODY: '#body';
SCHEDULED: '@scheduled';

NAMESPACE: 'namespace';
CONTEXT: 'generationContext';
CLASS: 'class';
INTERFACE: 'interface';
ENUM: 'enum';
STATES: 'states';
TRANSITIONS: 'transitions';
DEPENDS: 'depends';
ON: 'on';
INITIAL: 'initial';
PUBLISH: 'publish';
SUBSCRIBE: 'subscribe';

STRING_TYPE: 'String';
INTEGER_TYPE: 'Integer';
LONG_TYPE: 'Long';
BIGDECIMAL: 'BigDecimal';
FLOAT_TYPE: 'Float';
DOUBLE_TYPE: 'Double';
BOOLEAN_TYPE: 'Boolean';
DATE_TYPE: 'Date';
DATETIME_TYPE: 'LocalDateTime';
LIST_TYPE: 'List';
SET_TYPE: 'Set';
MAP_TYPE: 'Map';

REQUIRED: 'required';
UNIQUE: 'unique';
MIN: 'min';
MAX: 'max';
MINLENGTH: 'minlength';
MAXLENGTH: 'maxlength';
PATTERN: 'pattern';

// 添加新的词法规则
ARCHETYPE: 'archetype';
ACTION: 'action';
LAYER: 'layer';
ASSET: 'asset';
TEMPLATE: 'template';
CONSTRAINTS: 'constraints';
LBRACKET: '[';
RBRACKET: ']';

LPAREN: '(';
RPAREN: ')';
LBRACE: '{';
RBRACE: '}';
LANGLE: '<';
RANGLE: '>';
COLON: ':';
COMMA: ',';
ARROW: '->';
DOT: '.';

// 标识符必须在最后定义
ID: LETTER (LETTER | DIGIT | '_')*;
INTEGER: DIGIT+;

WS: [ \t\r\n]+ -> channel(HIDDEN);
LINE_COMMENT: '//' .*? '\n' -> channel(HIDDEN);
BLOCK_COMMENT: '/*' .*? '*/' -> channel(HIDDEN);

// 修改 TEXT 规则，去除方括号的转义
TEXT: ~[ \t\r\n{}@:.,#()<>[\]]+ ;
